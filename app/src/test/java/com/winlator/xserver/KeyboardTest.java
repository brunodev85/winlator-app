package com.winlator.xserver;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

// Goal: verify X11 Unicode keysym encoding, multi-char IME injection (Thai/Cyrillic/Latin-1),
// repeated-character release/repress ordering, and round-robin custom keycode allocation.
// Method: drive Keyboard.unicodeToKeysym and Keyboard.injectCharacters with a capturing
// listener that mirrors InputDeviceManager's keysym update contract and a manual release queue.
public class KeyboardTest {
    private static class RecordedEvent {
        final boolean press;
        final byte keycode;
        final int keysym;

        RecordedEvent(boolean press, byte keycode, int keysym) {
            this.press = press;
            this.keycode = keycode;
            this.keysym = keysym;
        }
    }

    @Test public void unicodeToKeysymEncodesLatin1AndUnicodeRanges() {
        assertEquals(0, Keyboard.unicodeToKeysym(0));
        assertEquals(0, Keyboard.unicodeToKeysym('\n'));
        assertEquals(0, Keyboard.unicodeToKeysym('\t'));
        assertEquals(0, Keyboard.unicodeToKeysym(0x1f));
        assertEquals(' ', Keyboard.unicodeToKeysym(' '));
        assertEquals('a', Keyboard.unicodeToKeysym('a'));
        assertEquals('~', Keyboard.unicodeToKeysym('~'));
        assertEquals(0, Keyboard.unicodeToKeysym(0x7f));
        assertEquals(0, Keyboard.unicodeToKeysym(0x9f));
        assertEquals(0xa0, Keyboard.unicodeToKeysym(0xa0));
        assertEquals(0xe9, Keyboard.unicodeToKeysym('é'));
        assertEquals(0xff, Keyboard.unicodeToKeysym(0xff));
        assertEquals(0x01000100, Keyboard.unicodeToKeysym(0x0100));
        assertEquals(0x01000e01, Keyboard.unicodeToKeysym('ก'));
        assertEquals(0x01000e49, Keyboard.unicodeToKeysym('\u0e49'));
        assertEquals(0x01000430, Keyboard.unicodeToKeysym('а'));
        assertEquals(0x0100ffff, Keyboard.unicodeToKeysym(0xffff));
        assertEquals(0, Keyboard.unicodeToKeysym(0xd800));
        assertEquals(0, Keyboard.unicodeToKeysym(0xdfff));
        assertEquals(0x0101f600, Keyboard.unicodeToKeysym(0x1f600));
        assertEquals(0x0110ffff, Keyboard.unicodeToKeysym(0x10ffff));
        assertEquals(0, Keyboard.unicodeToKeysym(0x110000));
        // Android KeyCharacterMap.COMBINING_ACCENT sets bit 31 (negative signed int).
        assertEquals(0, Keyboard.unicodeToKeysym(0x80000301));
    }

    @Test public void injectThaiWordWithCombiningMarksAndRepeatedChar() {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        List<RecordedEvent> events = new ArrayList<>();
        List<Runnable> pendingReleases = new ArrayList<>();

        keyboard.addOnKeyboardListener(new Keyboard.OnKeyboardListener() {
            @Override
            public void onKeyPress(byte keycode, int keysym) {
                if (keysym != 0 && !keyboard.hasKeysym(keycode, keysym)) {
                    keyboard.setKeysyms(keycode, keysym, keysym);
                }
                events.add(new RecordedEvent(true, keycode, keysym));
            }

            @Override
            public void onKeyRelease(byte keycode) {
                events.add(new RecordedEvent(false, keycode, 0));
            }
        });

        // "สวัสดี" has 6 codepoints with 'ส' (U+0E2A) repeated at index 0 and 3.
        keyboard.injectCharacters("\u0e2a\u0e27\u0e31\u0e2a\u0e14\u0e35", (task, delayMs) -> {
            assertEquals(30L, delayMs);
            pendingReleases.add(task);
        });

        int[] expectedPressKeysyms = {
            0x01000e2a, 0x01000e27, 0x01000e31, 0x01000e2a, 0x01000e14, 0x01000e35
        };
        List<Integer> pressKeysyms = new ArrayList<>();
        for (RecordedEvent ev : events) {
            if (ev.press) pressKeysyms.add(ev.keysym);
        }
        assertEquals(expectedPressKeysyms.length, pressKeysyms.size());
        for (int i = 0; i < expectedPressKeysyms.length; i++) {
            assertEquals(expectedPressKeysyms[i], pressKeysyms.get(i).intValue());
        }

        // Running the stale release for the first 'ส' must not release the second 'ส'.
        int eventsBeforeStaleRelease = events.size();
        pendingReleases.get(0).run();
        assertEquals(eventsBeforeStaleRelease, events.size());

        // Running the remaining scheduled releases frees all 5 distinct custom keycodes.
        for (int i = 1; i < pendingReleases.size(); i++) pendingReleases.get(i).run();
        int releaseCount = 0;
        for (RecordedEvent ev : events) if (!ev.press) releaseCount++;
        assertEquals(6, releaseCount);
    }

    @Test public void customKeycodesRotateRoundRobinWithoutWipingActiveSlots() {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        List<Byte> pressedKeycodes = new ArrayList<>();
        keyboard.addOnKeyboardListener(new Keyboard.OnKeyboardListener() {
            @Override
            public void onKeyPress(byte keycode, int keysym) {
                if (keysym != 0 && !keyboard.hasKeysym(keycode, keysym)) {
                    keyboard.setKeysyms(keycode, keysym, keysym);
                }
                pressedKeycodes.add(keycode);
            }

            @Override
            public void onKeyRelease(byte keycode) {}
        });

        XKeycode[] customKeys = XKeycode.getCustomKeys();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < customKeys.length + 2; i++) {
            sb.append((char)(0x0e01 + i));
        }

        keyboard.injectCharacters(sb.toString(), (task, delayMs) -> task.run());

        assertEquals(customKeys.length + 2, pressedKeycodes.size());
        assertEquals(customKeys[0].id, pressedKeycodes.get(customKeys.length).byteValue());
        assertEquals(customKeys[1].id, pressedKeycodes.get(customKeys.length + 1).byteValue());
        // Slot 2..last must keep their mappings instead of being wiped to 0.
        assertTrue(keyboard.hasKeysym(customKeys[2].id, 0x01000e03));
        assertTrue(keyboard.hasKeysym(customKeys[customKeys.length - 1].id,
                0x01000000 | (0x0e01 + customKeys.length - 1)));
    }

    @Test public void injectCharactersMapsNewlineTabAndSkipsInvalidSurrogates() {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        List<Byte> pressedKeycodes = new ArrayList<>();
        keyboard.addOnKeyboardListener(new Keyboard.OnKeyboardListener() {
            @Override
            public void onKeyPress(byte keycode, int keysym) {
                pressedKeycodes.add(keycode);
            }

            @Override
            public void onKeyRelease(byte keycode) {}
        });

        keyboard.injectCharacters("\n\t\ud800é", (task, delayMs) -> task.run());

        assertEquals(3, pressedKeycodes.size());
        assertEquals(XKeycode.KEY_ENTER.id, pressedKeycodes.get(0).byteValue());
        assertEquals(XKeycode.KEY_TAB.id, pressedKeycodes.get(1).byteValue());
        assertEquals(XKeycode.KEY_CUSTOM_1.id, pressedKeycodes.get(2).byteValue());
    }

    @Test public void longBurstSkipsPressedSlotsAndDefersOverflowBatch() {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        List<RecordedEvent> events = new ArrayList<>();
        List<Runnable> releaseQueue = new ArrayList<>();
        List<Runnable> batchQueue = new ArrayList<>();

        keyboard.addOnKeyboardListener(new Keyboard.OnKeyboardListener() {
            @Override
            public void onKeyPress(byte keycode, int keysym) {
                if (keysym != 0 && !keyboard.hasKeysym(keycode, keysym)) {
                    keyboard.setKeysyms(keycode, keysym, keysym);
                }
                events.add(new RecordedEvent(true, keycode, keysym));
            }

            @Override
            public void onKeyRelease(byte keycode) {
                events.add(new RecordedEvent(false, keycode, 0));
            }
        });

        Keyboard.DelayedReleaseScheduler scheduler = (task, delayMs) -> {
            if (delayMs == 30L) releaseQueue.add(task);
            else if (delayMs == 60L) batchQueue.add(task);
            else fail("unexpected delayMs: " + delayMs);
        };

        // Pre-populate slot 0 with U+0E01 and release it, leaving nextCustomKeyIndex at 1.
        keyboard.injectCharacters("\u0e01", (task, delayMs) -> task.run());
        events.clear();

        // Inject 20 distinct Thai chars (U+0E01..U+0E14) in one burst: first 17 must occupy
        // distinct slots without overwriting pressed slot 0, and chars 18..20 must defer to 60 ms.
        StringBuilder thai20 = new StringBuilder();
        for (int i = 0; i < 20; i++) thai20.append((char)(0x0e01 + i));
        keyboard.injectCharacters(thai20.toString(), scheduler);

        assertEquals(17, events.size());
        assertEquals(1, batchQueue.size());
        for (int i = 0; i < 17; i++) {
            assertEquals(0x01000e01 + i, events.get(i).keysym);
            assertTrue(keyboard.hasKeysym(events.get(i).keycode, 0x01000e01 + i));
        }

        // Release batch 1 (30 ms), then run deferred batch 2 (60 ms).
        for (Runnable r : new ArrayList<>(releaseQueue)) r.run();
        releaseQueue.clear();
        for (Runnable b : new ArrayList<>(batchQueue)) b.run();
        batchQueue.clear();

        List<Integer> allPresses = new ArrayList<>();
        for (RecordedEvent ev : events) if (ev.press) allPresses.add(ev.keysym);
        assertEquals(20, allPresses.size());
        for (int i = 0; i < 20; i++) {
            assertEquals(0x01000e01 + i, allPresses.get(i).intValue());
        }
    }
}
