package com.winlator.core;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.apache.commons.compress.compressors.xz.XZCompressorOutputStream;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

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
    public void acceptsOnlyStandardWineZDriveRootSymlink() throws Exception {
        ProtonPackageInstaller.validateRelativeLink(".wine/dosdevices/z:", "/");
        assertInvalidLink(".wine/dosdevices/c:", "/");
        assertInvalidLink("bin/wine", "/");
    }

    @Test
    public void rejectsSymlinkTargetsOutsideRuntime() throws Exception {
        assertInvalidLink("bin/wine", "../../outside");
        assertInvalidLink("link", "../outside");
        assertInvalidLink("bin/wine", "/system/bin/sh");
        assertInvalidLink("bin/wine", "C:/Windows/system32");
        assertInvalidLink("bin/wine", "");
    }

    @Test
    public void installsX86_64PrefixAndCopiesMatchingRuntimeDlls() throws Exception {
        File root = Files.createTempDirectory("proton-prefix").toFile();
        try {
            File runtime = new File(root, "runtime");
            File container = new File(root, "container");
            File x64 = new File(runtime, "lib/wine/x86_64-windows");
            File x86 = new File(runtime, "lib/wine/i386-windows");
            assertTrue(x64.mkdirs());
            assertTrue(x86.mkdirs());
            Files.write(new File(x64, "kernel32.dll").toPath(), new byte[] {1});
            Files.write(new File(x64, "tabtip.exe").toPath(), new byte[] {2});
            Files.write(new File(x64, "icu.dll").toPath(), new byte[] {3});
            Files.write(new File(x86, "wow64.dll").toPath(), new byte[] {4});

            File prefixPack = new File(runtime, "prefixPack.txz");
            writePrefixPack(prefixPack);

            ProtonPackageInstaller.installContainerPrefix(runtime, container);

            File windows = new File(container, ".wine/drive_c/windows");
            assertTrue(new File(container, ".wine/user.reg").isFile());
            assertTrue(new File(windows, "system32/kernel32.dll").isFile());
            assertTrue(new File(windows, "syswow64/wow64.dll").isFile());
            assertFalse(new File(windows, "system32/tabtip.exe").exists());
            assertFalse(new File(windows, "system32/icu.dll").exists());
        }
        finally {
            delete(root);
        }
    }

    @Test(expected = java.io.IOException.class)
    public void rejectsNonEmptyPrefixDestination() throws Exception {
        File root = Files.createTempDirectory("proton-prefix-nonempty").toFile();
        try {
            File runtime = new File(root, "runtime");
            File container = new File(root, "container");
            File x64 = new File(runtime, "lib/wine/x86_64-windows");
            File x86 = new File(runtime, "lib/wine/i386-windows");
            assertTrue(x64.mkdirs());
            assertTrue(x86.mkdirs());
            assertTrue(container.mkdirs());
            Files.write(new File(container, "keep.txt").toPath(), new byte[] {1});
            writePrefixPack(new File(runtime, "prefixPack.txz"));

            ProtonPackageInstaller.installContainerPrefix(runtime, container);
        }
        finally {
            delete(root);
        }
    }

    @Test(expected = java.io.IOException.class)
    public void rejectsMissingPrefixPack() throws Exception {
        File root = Files.createTempDirectory("proton-prefix-missing").toFile();
        try {
            File runtime = new File(root, "runtime");
            assertTrue(runtime.mkdirs());
            ProtonPackageInstaller.installContainerPrefix(runtime, new File(root, "container"));
        }
        finally {
            delete(root);
        }
    }

    private static void writePrefixPack(File file) throws Exception {
        try (FileOutputStream output = new FileOutputStream(file);
             XZCompressorOutputStream xz = new XZCompressorOutputStream(output);
             TarArchiveOutputStream tar = new TarArchiveOutputStream(xz)) {
            addDirectory(tar, ".wine/");
            addDirectory(tar, ".wine/drive_c/");
            addDirectory(tar, ".wine/drive_c/windows/");
            addDirectory(tar, ".wine/drive_c/windows/system32/");
            addDirectory(tar, ".wine/drive_c/windows/syswow64/");
            addFile(tar, ".wine/user.reg", "prefix".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void addDirectory(TarArchiveOutputStream tar, String name) throws Exception {
        TarArchiveEntry entry = new TarArchiveEntry(name);
        entry.setMode(0755);
        tar.putArchiveEntry(entry);
        tar.closeArchiveEntry();
    }

    private static void addFile(TarArchiveOutputStream tar, String name, byte[] bytes) throws Exception {
        TarArchiveEntry entry = new TarArchiveEntry(name);
        entry.setSize(bytes.length);
        entry.setMode(0644);
        tar.putArchiveEntry(entry);
        tar.write(bytes);
        tar.closeArchiveEntry();
    }

    private static void assertInvalidArchivePath(String path) throws Exception {
        try {
            ProtonPackageInstaller.validateArchiveName(path);
            fail("Expected invalid archive path: " + path);
        }
        catch (java.io.IOException expected) {
            // Expected validation failure.
        }
    }

    private static void assertInvalidLink(String name, String target) throws Exception {
        try {
            ProtonPackageInstaller.validateRelativeLink(name, target);
            fail("Expected invalid symbolic link: " + name + " -> " + target);
        }
        catch (java.io.IOException expected) {
            // Expected validation failure.
        }
    }

    private static void delete(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory() && !FileUtils.isSymlink(file)) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) delete(child);
        }
        file.delete();
    }
}
