package com.winlator.core;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class RuntimeManagerTest {
    @Test
    public void alwaysProvidesBuiltInWine() throws Exception {
        File directory = Files.createTempDirectory("runtime-catalog").toFile();
        try {
            ArrayList<RuntimeDescriptor> runtimes = new RuntimeManager(directory).getAvailableRuntimes();
            assertEquals(1, runtimes.size());
            assertEquals("builtin-wine", runtimes.get(0).getId());
            assertTrue(runtimes.get(0).isBuiltIn());
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void discoversOnlyPackagesWithMatchingChecksum() throws Exception {
        File directory = Files.createTempDirectory("runtime-catalog").toFile();
        try {
            byte[] packageBytes = "test runtime archive".getBytes(StandardCharsets.UTF_8);
            File packageFile = new File(directory, "wine-11-x86_64.tzst");
            try (FileOutputStream output = new FileOutputStream(packageFile)) {
                output.write(packageBytes);
            }

            String checksum = sha256(packageBytes);
            writeMetadata(directory, "wine11", "Wine 11 x86_64", "WINE",
                    packageFile.getName(), checksum);

            ArrayList<RuntimeDescriptor> runtimes = new RuntimeManager(directory).getAvailableRuntimes();
            assertEquals(2, runtimes.size());
            assertEquals("wine11", runtimes.get(1).getId());
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void rejectsChecksumMismatchAndPathTraversal() throws Exception {
        File directory = Files.createTempDirectory("runtime-catalog").toFile();
        try {
            File packageFile = new File(directory, "payload.tzst");
            Files.write(packageFile.toPath(), "payload".getBytes(StandardCharsets.UTF_8));

            writeMetadata(directory, "bad-checksum", "Bad checksum", "WINE",
                    packageFile.getName(), repeat('0', 64));
            writeMetadata(directory, "path-escape", "Path escape", "WINE",
                    "../payload.tzst", repeat('0', 64));

            assertEquals(1, new RuntimeManager(directory).getAvailableRuntimes().size());
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void installedRuntimeRemainsLaunchableAfterArchiveIsRemoved() throws Exception {
        File directory = Files.createTempDirectory("runtime-archive-removed").toFile();
        try {
            byte[] archive = "archive".getBytes(StandardCharsets.UTF_8);
            File packageFile = new File(directory, "wine11.tzst");
            Files.write(packageFile.toPath(), archive);
            File installed = new File(directory, "wine11/bin");
            assertTrue(installed.mkdirs());
            File wine = new File(installed, "wine");
            writeElfHeader(wine, 2, 1, 62);
            assertTrue(wine.setExecutable(true, false));
            Files.write(new File(directory, "wine11/container-pattern.tzst").toPath(), new byte[] {1});
            writeMetadata(directory, "wine11", "Wine 11", "WINE",
                    packageFile.getName(), sha256(archive));

            assertTrue(packageFile.delete());
            RuntimeManager manager = new RuntimeManager(directory);
            assertEquals("wine11", manager.getRuntime("wine11").getId());
            assertEquals(2, manager.getLaunchableRuntimes().size());
            assertEquals(1, manager.getAvailableRuntimes().size());
        }
        finally {
            delete(directory);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonX64Architecture() {
        new RuntimeDescriptor("test", "Test", RuntimeDescriptor.Type.WINE,
                "arm64", "test.tzst", repeat('a', 64), false);
    }

    @Test
    public void identifiesX86_64ElfByMachineNotOnlyClass() throws Exception {
        File directory = Files.createTempDirectory("elf-machine").toFile();
        try {
            File x86 = new File(directory, "wine-x86_64");
            File arm = new File(directory, "wine-arm64");
            File truncated = new File(directory, "truncated");
            writeElfHeader(x86, 2, 1, 62);
            writeElfHeader(arm, 2, 1, 183);
            Files.write(truncated.toPath(), new byte[] {0x7f, 'E', 'L', 'F', 2});

            assertTrue(ElfHelper.is64Bit(x86));
            assertTrue(ElfHelper.is64BitX86_64(x86));
            assertFalse(ElfHelper.is64BitX86_64(arm));
            assertTrue(ElfHelper.is64BitArm64(arm));
            assertFalse(ElfHelper.is64BitX86_64(truncated));
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void prefersValidWine64EntryPoint() throws Exception {
        File directory = Files.createTempDirectory("elf-entrypoint").toFile();
        try {
            File bin = new File(directory, "bin");
            assertTrue(bin.mkdirs());
            File wine = new File(bin, "wine");
            File wine64 = new File(bin, "wine64");
            writeElfHeader(wine, 2, 1, 62);
            writeElfHeader(wine64, 2, 1, 62);
            assertEquals(wine64, ElfHelper.findX86_64WineExecutable(directory));
        }
        finally { delete(directory); }
    }

    @Test
    public void fallsBackToWineWhenWine64HasWrongArchitecture() throws Exception {
        File directory = Files.createTempDirectory("elf-entrypoint").toFile();
        try {
            File bin = new File(directory, "bin");
            assertTrue(bin.mkdirs());
            File wine = new File(bin, "wine");
            File wine64 = new File(bin, "wine64");
            writeElfHeader(wine, 2, 1, 62);
            writeElfHeader(wine64, 2, 1, 183);
            assertEquals(wine, ElfHelper.findX86_64WineExecutable(directory));
        }
        finally { delete(directory); }
    }

    @Test
    public void rejectsNonExecutableElfTypesAndInvalidElfVersion() throws Exception {
        File directory = Files.createTempDirectory("elf-validation").toFile();
        try {
            File bin = new File(directory, "bin");
            assertTrue(bin.mkdirs());
            File relocatable = new File(bin, "wine-relocatable");
            File badVersion = new File(bin, "wine-bad-version");
            writeElfHeader(relocatable, 2, 1, 62, 1, 1);
            writeElfHeader(badVersion, 2, 1, 62, 2, 2);
            assertFalse(ElfHelper.is64BitX86_64(relocatable));
            assertFalse(ElfHelper.is64BitX86_64(badVersion));
            assertNull(ElfHelper.findX86_64WineExecutable(directory));
        }
        finally { delete(directory); }
    }

    @Test
    public void runtimeManagerRejectsArm64ElfForX86_64Runtime() throws Exception {
        File directory = Files.createTempDirectory("runtime-elf").toFile();
        try {
            byte[] packageBytes = "runtime archive placeholder".getBytes(StandardCharsets.UTF_8);
            File packageFile = new File(directory, "wine11.tzst");
            Files.write(packageFile.toPath(), packageBytes);
            File installed = new File(directory, "wine11/bin");
            assertTrue(installed.mkdirs());
            writeElfHeader(new File(installed, "wine"), 2, 1, 183);
            File prefix = new File(directory, "wine11/container-pattern.tzst");
            Files.write(prefix.toPath(), new byte[] {1});
            writeMetadata(directory, "wine11", "Wine 11", "WINE",
                    packageFile.getName(), sha256(packageBytes));

            RuntimeManager manager = new RuntimeManager(directory);
            assertEquals("builtin-wine", manager.getRuntime("wine11").getId());
            assertEquals(1, manager.getLaunchableRuntimes().size());
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void runtimeManagerAcceptsX86_64ElfForX86_64Runtime() throws Exception {
        File directory = Files.createTempDirectory("runtime-elf").toFile();
        try {
            byte[] packageBytes = "runtime archive placeholder".getBytes(StandardCharsets.UTF_8);
            File packageFile = new File(directory, "wine11.tzst");
            Files.write(packageFile.toPath(), packageBytes);
            File installed = new File(directory, "wine11/bin");
            assertTrue(installed.mkdirs());
            File wine = new File(installed, "wine");
            writeElfHeader(wine, 2, 1, 62);
            assertTrue(wine.setExecutable(true, false));
            File prefix = new File(directory, "wine11/container-pattern.tzst");
            Files.write(prefix.toPath(), new byte[] {1});
            writeMetadata(directory, "wine11", "Wine 11", "WINE",
                    packageFile.getName(), sha256(packageBytes));

            RuntimeManager manager = new RuntimeManager(directory);
            assertEquals("wine11", manager.getRuntime("wine11").getId());
            assertEquals(2, manager.getLaunchableRuntimes().size());
        }
        finally {
            delete(directory);
        }
    }

    @Test
    public void runtimeManagerRejectsNonExecutableWineEntrypoint() throws Exception {
        File directory = Files.createTempDirectory("runtime-permissions").toFile();
        try {
            byte[] packageBytes = "runtime archive placeholder".getBytes(StandardCharsets.UTF_8);
            File packageFile = new File(directory, "wine11.tzst");
            Files.write(packageFile.toPath(), packageBytes);
            File installed = new File(directory, "wine11/bin");
            assertTrue(installed.mkdirs());
            File wine = new File(installed, "wine");
            writeElfHeader(wine, 2, 1, 62);
            assertTrue(wine.setExecutable(false, false));
            assertFalse(wine.canExecute());
            Files.write(new File(directory, "wine11/container-pattern.tzst").toPath(), new byte[] {1});
            writeMetadata(directory, "wine11", "Wine 11", "WINE",
                    packageFile.getName(), sha256(packageBytes));

            RuntimeManager manager = new RuntimeManager(directory);
            assertEquals("builtin-wine", manager.getRuntime("wine11").getId());
            assertEquals(1, manager.getLaunchableRuntimes().size());
        }
        finally {
            delete(directory);
        }
    }

    private static void writeElfHeader(File file, int elfClass, int dataEncoding, int machine) throws Exception {
        writeElfHeader(file, elfClass, dataEncoding, machine, 2, 1);
    }

    private static void writeElfHeader(File file, int elfClass, int dataEncoding, int machine,
                                       int type, int version) throws Exception {
        byte[] header = new byte[24];
        header[0] = 0x7f;
        header[1] = 'E';
        header[2] = 'L';
        header[3] = 'F';
        header[4] = (byte)elfClass;
        header[5] = (byte)dataEncoding;
        header[6] = 1;
        if (dataEncoding == 1) {
            header[16] = (byte)(type & 0xff);
            header[17] = (byte)((type >>> 8) & 0xff);
            header[18] = (byte)(machine & 0xff);
            header[19] = (byte)((machine >>> 8) & 0xff);
            header[20] = (byte)(version & 0xff);
            header[21] = (byte)((version >>> 8) & 0xff);
            header[22] = (byte)((version >>> 16) & 0xff);
            header[23] = (byte)((version >>> 24) & 0xff);
        }
        else {
            header[16] = (byte)((type >>> 8) & 0xff);
            header[17] = (byte)(type & 0xff);
            header[18] = (byte)((machine >>> 8) & 0xff);
            header[19] = (byte)(machine & 0xff);
            header[20] = (byte)((version >>> 24) & 0xff);
            header[21] = (byte)((version >>> 16) & 0xff);
            header[22] = (byte)((version >>> 8) & 0xff);
            header[23] = (byte)(version & 0xff);
        }
        Files.write(file.toPath(), header);
    }

    private static void writeMetadata(File directory, String id, String name, String type,
                                      String packageName, String checksum) throws Exception {
        String value = "id=" + id + "\nname=" + name + "\ntype=" + type
                + "\narchitecture=x86_64\npackage=" + packageName + "\nsha256=" + checksum + "\n";
        Files.write(new File(directory, id + ".runtime.properties").toPath(),
                value.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder result = new StringBuilder();
        for (byte value : digest) result.append(String.format("%02x", value & 0xff));
        return result.toString();
    }

    private static String repeat(char value, int count) {
        StringBuilder result = new StringBuilder(count);
        for (int i = 0; i < count; i++) result.append(value);
        return result.toString();
    }

    private static void delete(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        file.delete();
    }
}
