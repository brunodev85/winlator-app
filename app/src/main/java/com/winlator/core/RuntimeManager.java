package com.winlator.core;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Discovers validated runtime packages from a dedicated directory.
 *
 * Each package is described by a sibling file named <id>.runtime.properties.
 * Invalid metadata, missing packages, and checksum mismatches are ignored.
 */
public final class RuntimeManager {
    private final File runtimeDirectory;

    public RuntimeManager(File runtimeDirectory) {
        if (runtimeDirectory == null) throw new IllegalArgumentException("Runtime directory is required");
        this.runtimeDirectory = runtimeDirectory;
    }

    public ArrayList<RuntimeDescriptor> getAvailableRuntimes() {
        ArrayList<RuntimeDescriptor> runtimes = new ArrayList<>();
        runtimes.add(RuntimeDescriptor.builtInWine());

        File[] metadataFiles = runtimeDirectory.listFiles((dir, name) -> name.endsWith(".runtime.properties"));
        if (metadataFiles == null) return runtimes;

        Set<String> seenIds = new HashSet<>();
        seenIds.add("builtin-wine");

        for (File metadataFile : metadataFiles) {
            RuntimeDescriptor descriptor = readDescriptor(metadataFile, true);
            if (descriptor == null || seenIds.contains(descriptor.getId())) continue;
            runtimes.add(descriptor);
            seenIds.add(descriptor.getId());
        }

        Collections.sort(runtimes.subList(1, runtimes.size()), Comparator.comparing(RuntimeDescriptor::getDisplayName));
        return runtimes;
    }

    /**
     * Returns only runtimes that are installed and have a valid 64-bit Wine
     * executable. Proton variants remain hidden until a dedicated adapter exists.
     */
    public ArrayList<RuntimeDescriptor> getLaunchableRuntimes() {
        ArrayList<RuntimeDescriptor> result = new ArrayList<>();
        result.add(RuntimeDescriptor.builtInWine());
        File[] metadataFiles = runtimeDirectory.listFiles((dir, name) -> name.endsWith(".runtime.properties"));
        if (metadataFiles == null) return result;
        Set<String> seenIds = new HashSet<>();
        seenIds.add("builtin-wine");
        for (File metadataFile : metadataFiles) {
            RuntimeDescriptor descriptor = readDescriptor(metadataFile, false);
            if (descriptor == null || seenIds.contains(descriptor.getId()) ||
                    descriptor.getType() != RuntimeDescriptor.Type.WINE) continue;
            File packageFile = descriptor.resolvePackage(runtimeDirectory);
            File installed = new File(runtimeDirectory, descriptor.getId());
            File wine = new File(installed, "bin/wine");
            File wine64 = new File(installed, "bin/wine64");
            File executable = wine64.isFile() ? wine64 : wine;
            File prefixTemplate = new File(installed, "container-pattern.tzst");
            if (packageFile != null && packageFile.isFile() &&
                    executable.isFile() && ElfHelper.is64BitX86_64(executable) &&
                    prefixTemplate.isFile() && prefixTemplate.length() > 0) {
                result.add(descriptor);
                seenIds.add(descriptor.getId());
            }
        }
        Collections.sort(result.subList(1, result.size()), Comparator.comparing(RuntimeDescriptor::getDisplayName));
        return result;
    }

    /** Returns a matching installed runtime, or built-in Wine for missing/invalid ids. */
    public RuntimeDescriptor getRuntime(String runtimeId) {
        if (runtimeId == null || runtimeId.trim().isEmpty() || "builtin-wine".equals(runtimeId)) {
            return RuntimeDescriptor.builtInWine();
        }
        File[] metadataFiles = runtimeDirectory.listFiles((dir, name) ->
                name.equals(runtimeId + ".runtime.properties"));
        if (metadataFiles == null || metadataFiles.length != 1) return RuntimeDescriptor.builtInWine();

        // Package integrity is verified during installation. Avoid hashing a
        // potentially multi-hundred-megabyte archive on every RootFS startup.
        RuntimeDescriptor descriptor = readDescriptor(metadataFiles[0], false);
        if (descriptor == null || descriptor.getType() != RuntimeDescriptor.Type.WINE) {
            return RuntimeDescriptor.builtInWine();
        }

        File installed = new File(runtimeDirectory, descriptor.getId());
        File wine = new File(installed, "bin/wine");
        File wine64 = new File(installed, "bin/wine64");
        File executable = wine64.isFile() ? wine64 : wine;
        File prefixTemplate = new File(installed, "container-pattern.tzst");
        if (!executable.isFile() || !ElfHelper.is64BitX86_64(executable) ||
                !prefixTemplate.isFile() || prefixTemplate.length() == 0) {
            return RuntimeDescriptor.builtInWine();
        }
        return descriptor;
    }

    private RuntimeDescriptor readDescriptor(File metadataFile, boolean verifyChecksum) {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(metadataFile)) {
            properties.load(input);
            String id = required(properties, "id");
            String displayName = required(properties, "name");
            RuntimeDescriptor.Type type = RuntimeDescriptor.parseType(required(properties, "type"));
            String architecture = required(properties, "architecture");
            String packageName = required(properties, "package");
            String checksum = required(properties, "sha256");

            RuntimeDescriptor descriptor = new RuntimeDescriptor(id, displayName, type,
                    architecture, packageName, checksum, false);
            File packageFile = descriptor.resolvePackage(runtimeDirectory);
            if (packageFile == null || !packageFile.isFile() ||
                    (verifyChecksum && !checksumMatches(packageFile, checksum))) {
                return null;
            }
            return descriptor;
        }
        catch (Exception e) {
            return null;
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing runtime metadata: " + key);
        }
        return value.trim();
    }

    private static boolean checksumMatches(File file, String expected) {
        try (FileInputStream input = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);

            StringBuilder actual = new StringBuilder(64);
            for (byte value : digest.digest()) actual.append(String.format("%02x", value & 0xff));
            return actual.toString().equalsIgnoreCase(expected);
        }
        catch (Exception e) {
            return false;
        }
    }
}
