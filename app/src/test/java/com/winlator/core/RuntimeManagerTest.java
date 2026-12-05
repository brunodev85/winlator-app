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

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonX64Architecture() {
        new RuntimeDescriptor("test", "Test", RuntimeDescriptor.Type.WINE,
                "arm64", "test.tzst", repeat('a', 64), false);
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
