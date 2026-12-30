package com.winlator;

import android.content.SharedPreferences;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Goal: verify Box64 version matching, numeric floor comparison, and preference persistence on update.
// Method: test isKnownBox64Version, enforceMinBox64Version, compareVersions, and updateBox64Preference
// with in-memory SharedPreferences proxies.
public class Box64VersionTest {
    private static final List<String> NONE = Collections.emptyList();

    private static SharedPreferences fakePrefs(Map<String, String> backing) {
        return (SharedPreferences)Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class},
            (proxy, method, args) -> {
                if ("getString".equals(method.getName())) {
                    String key = (String)args[0];
                    return backing.containsKey(key) ? backing.get(key) : args[1];
                }
                throw new UnsupportedOperationException(method.getName());
            }
        );
    }

    private static SharedPreferences.Editor fakeEditor(Map<String, String> writes) {
        return (SharedPreferences.Editor)Proxy.newProxyInstance(
            SharedPreferences.Editor.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.Editor.class},
            (proxy, method, args) -> {
                if ("putString".equals(method.getName())) {
                    writes.put((String)args[0], (String)args[1]);
                    return proxy;
                }
                throw new UnsupportedOperationException(method.getName());
            }
        );
    }

    @Test public void builtinVersionIsKept() {
        assertTrue(SettingsFragment.isKnownBox64Version("0.4.4", Arrays.asList("0.4.4"), NONE));
    }

    @Test public void installedVersionIsKept() {
        assertTrue(SettingsFragment.isKnownBox64Version("0.4.5", Arrays.asList("0.4.4"), Arrays.asList("0.4.5")));
    }

    @Test public void missingVersionIsNotKnown() {
        assertFalse(SettingsFragment.isKnownBox64Version("0.3.6", Arrays.asList("0.4.4"), Arrays.asList("0.4.5")));
    }

    @Test public void builtinMatchIgnoresCase() {
        assertTrue(SettingsFragment.isKnownBox64Version("0.4.4-custom", Arrays.asList("0.4.4-Custom"), NONE));
    }

    @Test public void installedDisplayNameMatchesStoredIdentifier() {
        assertTrue(SettingsFragment.isKnownBox64Version("0.4.5-dev", NONE, Arrays.asList("0.4.5 Dev")));
    }

    @Test public void nullVersionIsNotKnown() {
        assertFalse(SettingsFragment.isKnownBox64Version(null, Arrays.asList("0.4.4"), Arrays.asList("0.4.5")));
    }

    // The breaking-change floor: unset floor never forces, below-floor bumps up, at/above stays
    @Test public void unsetFloorKeepsAnyPick() {
        assertEquals("0.3.6", SettingsFragment.enforceMinBox64Version("0.3.6", ""));
        assertEquals("0.3.6", SettingsFragment.enforceMinBox64Version("0.3.6", null));
        assertNull(SettingsFragment.enforceMinBox64Version(null, "0.4.4"));
    }

    @Test public void pickBelowFloorBumpsToFloor() {
        assertEquals("0.4.4", SettingsFragment.enforceMinBox64Version("0.3.6", "0.4.4"));
    }

    @Test public void pickAtFloorStays() {
        assertEquals("0.4.4", SettingsFragment.enforceMinBox64Version("0.4.4", "0.4.4"));
    }

    @Test public void pickAboveFloorStays() {
        assertEquals("0.4.5", SettingsFragment.enforceMinBox64Version("0.4.5", "0.4.4"));
    }

    @Test public void customSuffixComparesByNumericPart() {
        assertEquals("0.4.4-custom", SettingsFragment.enforceMinBox64Version("0.4.4-custom", "0.4.4"));
    }

    @Test public void twoDigitSegmentOrdersNumerically() {
        assertTrue(SettingsFragment.compareVersions("0.4.10", "0.4.9") > 0);
    }

    @Test public void shorterVersionPadsWithZero() {
        assertTrue(SettingsFragment.compareVersions("0.4", "0.4.1") < 0);
    }

    @Test public void newerMajorBeatsOlder() {
        assertTrue(SettingsFragment.compareVersions("1.0", "0.9") > 0);
    }

    @Test public void nonNumericSegmentComparesAsZero() {
        assertEquals(0, SettingsFragment.compareVersions("custom", "0"));
    }

    @Test public void tenDigitSegmentCapsInsteadOfOverflow() {
        assertEquals(0, SettingsFragment.compareVersions("9999999999", "999999999"));
        assertTrue(SettingsFragment.compareVersions("999999999", "999999998") > 0);
    }

    @Test public void floorBumpWritesRunnableFloorToPreferences() {
        Map<String, String> backing = Collections.singletonMap("box64_version", "0.3.6");
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "0.4.4", "0.4.4", Arrays.asList("0.4.4"), Arrays.asList("0.3.6")
        );
        assertEquals("0.4.4", writes.get("box64_version"));
    }

    @Test public void floorBumpFallsBackToDefaultWhenFloorIsNotRunnable() {
        Map<String, String> backing = Collections.singletonMap("box64_version", "0.3.6");
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "0.4.4", "0.4.5", Arrays.asList("0.4.5"), Arrays.asList("0.3.6")
        );
        assertEquals("0.4.5", writes.get("box64_version"));
    }

    @Test public void runnablePickAtOrAboveFloorLeavesPreferencesUnchanged() {
        Map<String, String> backing = Collections.singletonMap("box64_version", "0.4.5");
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "0.4.4", "0.4.4", Arrays.asList("0.4.4"), Arrays.asList("0.4.5")
        );
        assertTrue(writes.isEmpty());
    }

    @Test public void unsetFloorKeepsRunnablePickWithoutWriting() {
        Map<String, String> backing = Collections.singletonMap("box64_version", "0.3.6");
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "", "0.4.4", Arrays.asList("0.4.4"), Arrays.asList("0.3.6")
        );
        assertTrue(writes.isEmpty());
    }

    @Test public void missingStoredPickResetsToDefault() {
        Map<String, String> backing = Collections.singletonMap("box64_version", "0.3.6");
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "", "0.4.4", Arrays.asList("0.4.4"), NONE
        );
        assertEquals("0.4.4", writes.get("box64_version"));
    }

    @Test public void nullStoredPickResetsToDefault() {
        Map<String, String> backing = new HashMap<>();
        backing.put("box64_version", null);
        Map<String, String> writes = new HashMap<>();
        SettingsFragment.updateBox64Preference(
            fakePrefs(backing), fakeEditor(writes),
            "0.4.4", "0.4.4", Arrays.asList("0.4.4"), NONE
        );
        assertEquals("0.4.4", writes.get("box64_version"));
    }
}
