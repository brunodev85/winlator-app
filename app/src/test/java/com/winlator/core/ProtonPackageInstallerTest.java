package com.winlator.core;

import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class ProtonPackageInstallerTest {
    @Test
    public void acceptsNormalArchivePaths() throws Exception {
        ProtonPackageInstaller.validateArchiveName("bin/wine");
        ProtonPackageInstaller.validateArchiveName("lib/wine/x86_64-windows/kernel32.dll");
        ProtonPackageInstaller.validateArchiveName("share/fonts/conf.avail");
    }

    @Test
    public void rejectsArchivePathTraversal() throws Exception {
        assertInvalidArchivePath("../outside");
        assertInvalidArchivePath("bin/../../outside");
        assertInvalidArchivePath("bin\\\\..\\\\outside");
        assertInvalidArchivePath("/absolute/path");
        assertInvalidArchivePath("C:/absolute/path");
        assertInvalidArchivePath("");
    }

    @Test
    public void acceptsRelativeSymlinkInsideRuntime() throws Exception {
        ProtonPackageInstaller.validateRelativeLink("bin/wine", "wine64");
        ProtonPackageInstaller.validateRelativeLink("lib/wine/libwine.so", "../lib64/libwine.so");
        ProtonPackageInstaller.validateRelativeLink("share/data/current", "../versions/v1");
    }

    @Test
    public void rejectsSymlinkTargetsOutsideRuntime() throws Exception {
        assertInvalidLink("bin/wine", "../../outside");
        assertInvalidLink("link", "../outside");
        assertInvalidLink("bin/wine", "/system/bin/sh");
        assertInvalidLink("bin/wine", "C:/Windows/system32");
        assertInvalidLink("bin/wine", "");
    }

    private static void assertInvalidArchivePath(String path) throws Exception {
        try {
            ProtonPackageInstaller.validateArchiveName(path);
            fail("Expected invalid archive path: " + path);
        }
        catch (IOException expected) {
            // Expected validation failure.
        }
    }

    private static void assertInvalidLink(String name, String target) throws Exception {
        try {
            ProtonPackageInstaller.validateRelativeLink(name, target);
            fail("Expected invalid symbolic link: " + name + " -> " + target);
        }
        catch (IOException expected) {
            // Expected validation failure.
        }
    }
}
