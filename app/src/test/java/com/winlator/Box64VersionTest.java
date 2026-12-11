package com.winlator;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Box64VersionTest {
    private static final List<String> NONE = Collections.emptyList();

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
    }
}
