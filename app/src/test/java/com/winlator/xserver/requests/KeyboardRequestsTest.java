package com.winlator.xserver.requests;

import com.winlator.xserver.Keyboard;
import com.winlator.xserver.XKeycode;
import com.winlator.xserver.errors.BadValue;

import org.junit.Test;

import static org.junit.Assert.*;

// Goal: verify GetKeyboardMapping returns count * KEYSYMS_PER_KEYCODE entries from the
// right keycode offset (including unsigned keycodes >= 128) and rejects out-of-range queries.
// Method: populate standard and custom keysyms in Keyboard and query full, partial, high, and
// invalid ranges through KeyboardRequests.getKeyboardMappingKeysyms.
public class KeyboardRequestsTest {
    @Test public void fullRangeCoversAllKeycodesWithTwoKeysymsEach() throws BadValue {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        keyboard.setKeysyms(XKeycode.KEY_CUSTOM_1.id, 0x01000e01, 0x01000e01);

        int[] mapped = KeyboardRequests.getKeyboardMappingKeysyms(
                keyboard, Keyboard.MIN_KEYCODE, Keyboard.KEYS_COUNT);

        assertEquals(Keyboard.KEYS_COUNT * Keyboard.KEYSYMS_PER_KEYCODE, mapped.length);
        int aOffset = (XKeycode.KEY_A.id - Keyboard.MIN_KEYCODE) * Keyboard.KEYSYMS_PER_KEYCODE;
        assertEquals('a', mapped[aOffset]);
        assertEquals('A', mapped[aOffset + 1]);
        int customOffset = (XKeycode.KEY_CUSTOM_1.id - Keyboard.MIN_KEYCODE) * Keyboard.KEYSYMS_PER_KEYCODE;
        assertEquals(0x01000e01, mapped[customOffset]);
        assertEquals(0x01000e01, mapped[customOffset + 1]);
    }

    @Test public void singleKeycodeQueryUsesKeysymsPerKeycodeStride() throws BadValue {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        keyboard.setKeysyms(XKeycode.KEY_CUSTOM_1.id, 0x01000e01, 0x01000e02);

        int[] mapped = KeyboardRequests.getKeyboardMappingKeysyms(
                keyboard, XKeycode.KEY_CUSTOM_1.id, 1);

        assertArrayEquals(new int[]{0x01000e01, 0x01000e02}, mapped);
    }

    @Test public void highUnsignedKeycodeQueryDoesNotOverflowOrThrow() throws BadValue {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        keyboard.setKeysyms((byte)255, 0x01000e01, 0x01000e01);

        int[] mapped = KeyboardRequests.getKeyboardMappingKeysyms(keyboard, 255, 1);

        assertArrayEquals(new int[]{0x01000e01, 0x01000e01}, mapped);
    }

    @Test public void outOfRangeQueriesThrowBadValue() {
        Keyboard keyboard = Keyboard.createKeyboard(null);
        try {
            KeyboardRequests.getKeyboardMappingKeysyms(keyboard, Keyboard.MIN_KEYCODE - 1, 1);
            fail("expected BadValue for firstKeycode < MIN_KEYCODE");
        }
        catch (BadValue expected) {}

        try {
            KeyboardRequests.getKeyboardMappingKeysyms(keyboard, Keyboard.MAX_KEYCODE, 2);
            fail("expected BadValue for range past MAX_KEYCODE");
        }
        catch (BadValue expected) {}

        try {
            KeyboardRequests.getKeyboardMappingKeysyms(keyboard, Keyboard.MIN_KEYCODE, -1);
            fail("expected BadValue for negative count");
        }
        catch (BadValue expected) {}
    }
}
