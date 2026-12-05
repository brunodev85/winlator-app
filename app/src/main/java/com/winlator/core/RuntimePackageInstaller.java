package com.winlator.core;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.zstandard.ZstdCompressorInputStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Installs verified standalone Wine runtime packages.
 * Proton variants deliberately require a separate launch adapter and are not
 * extracted as if they were ordinary Wine runtimes.
 */
public final class RuntimePackageInstaller {
    private RuntimePackageInstaller() {}

    /**
     * Imports a user-selected standalone Wine archive and creates its metadata.
     * The source file is copied into the runtime directory for future discovery.
     */
    public static File importPackage(File sourcePackage, String id, String displayName,
                                     File runtimeDirectory) throws IOException {
        if (sourcePackage == null || !sourcePackage.isFile() || runtimeDirectory == null) {
            throw new IllegalArgumentException("A runtime package and destination are required");
        }
        if (!runtimeDirectory.exists() && !runtimeDirectory.mkdirs()) {
            throw new IOException("Unable to create runtime directory");
        }
        if (id == null || !id.matches("[a-z0-9][a-z0-9._-]{0,63}") || "builtin-wine".equals(id)) {
            throw new IOException("Invalid runtime identifier");
        }
        if (new File(runtimeDirectory, id).exists() ||
                new File(runtimeDirectory, id + ".runtime.properties").exists()) {
            throw new IOException("A runtime with this identifier is already installed");
        }

        String packageName = id + ".tzst";
        File packageFile = new File(runtimeDirectory, packageName);
        File packageTemp = new File(runtimeDirectory, "." + packageName + ".importing");
        File metadataFile = new File(runtimeDirectory, id + ".runtime.properties");
        File metadataTemp = new File(runtimeDirectory, "." + id + ".runtime.properties.tmp");
        File installed = null;
        try {
            copyFile(sourcePackage, packageTemp);
            if (!packageTemp.renameTo(packageFile)) throw new IOException("Unable to store runtime package");

            String checksum = calculateSha256(packageFile);
            RuntimeDescriptor descriptor = new RuntimeDescriptor(id, displayName,
                    RuntimeDescriptor.Type.WINE, RuntimeDescriptor.X86_64,
                    packageName, checksum, false);
            installed = install(descriptor, runtimeDirectory);

            java.util.Properties properties = new java.util.Properties();
            properties.setProperty("id", descriptor.getId());
            properties.setProperty("name", descriptor.getDisplayName());
            properties.setProperty("type", "WINE");
            properties.setProperty("architecture", RuntimeDescriptor.X86_64);
            properties.setProperty("package", descriptor.getPackageFileName());
            properties.setProperty("sha256", descriptor.getSha256());
            try (FileOutputStream output = new FileOutputStream(metadataTemp)) {
                properties.store(output, "Winlator standalone Wine runtime");
                output.getFD().sync();
            }
            if (!metadataTemp.renameTo(metadataFile)) throw new IOException("Unable to save runtime metadata");
            return installed;
        }
        catch (IOException | RuntimeException e) {
            if (installed != null) deleteRecursively(installed);
            packageTemp.delete();
            metadataTemp.delete();
            if (!metadataFile.exists()) packageFile.delete();
            throw e;
        }
    }

    private static void copyFile(File source, File destination) throws IOException {
        try (InputStream input = new FileInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[32768];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            output.getFD().sync();
        }
    }

    private static String calculateSha256(File file) throws IOException {
        try (InputStream input = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[32768];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
            StringBuilder value = new StringBuilder(64);
            for (byte item : digest.digest()) value.append(String.format("%02x", item & 0xff));
            return value.toString();
        }
        catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 is unavailable", e);
        }
    }

    public static File install(RuntimeDescriptor descriptor, File runtimeDirectory) throws IOException {
        if (descriptor == null || runtimeDirectory == null) {
            throw new IllegalArgumentException("Runtime descriptor and directory are required");
        }
        if (descriptor.isBuiltIn()) return null;
        if (descriptor.getType() != RuntimeDescriptor.Type.WINE) {
            throw new IOException("This runtime type needs a dedicated launcher adapter");
        }

        File packageFile = descriptor.resolvePackage(runtimeDirectory);
        if (packageFile == null || !packageFile.isFile() ||
                !checksumMatches(packageFile, descriptor.getSha256())) {
            throw new IOException("Runtime package is missing or its SHA-256 checksum is invalid");
        }

        if (!runtimeDirectory.exists() && !runtimeDirectory.mkdirs()) {
            throw new IOException("Unable to create runtime directory");
        }

        File staging = new File(runtimeDirectory, ".staging-" + descriptor.getId());
        File destination = new File(runtimeDirectory, descriptor.getId());
        deleteRecursively(staging);
        if (!staging.mkdirs()) throw new IOException("Unable to create staging directory");

        try {
            extractSafely(packageFile, staging);
            File runtimeRoot = findRuntimeRoot(staging);
            File wine = new File(runtimeRoot, "bin/wine");
            File wine64 = new File(runtimeRoot, "bin/wine64");
            File executable = ElfHelper.findX86_64WineExecutable(runtimeRoot);
            File prefixTemplate = new File(runtimeRoot, "container-pattern.tzst");
            if (!wine.isFile() || executable == null || !executable.isFile()) {
                throw new IOException("Package must contain bin/wine and a 64-bit Wine executable");
            }
            // Launcher commands resolve "wine" through PATH. Some archives
            // omit mode bits, so make both the wrapper and ELF entry point
            // executable rather than fixing only wine64.
            ensureExecutable(wine, "bin/wine");
            if (wine64.isFile() && !wine64.equals(wine)) {
                ensureExecutable(wine64, "bin/wine64");
            }
            if (!prefixTemplate.isFile() || prefixTemplate.length() == 0) {
                throw new IOException("Package must include a non-empty container-pattern.tzst generated by this Wine runtime");
            }

            File finalStaging = staging;
            if (!runtimeRoot.equals(staging)) {
                finalStaging = new File(runtimeDirectory, ".ready-" + descriptor.getId());
                deleteRecursively(finalStaging);
                if (!runtimeRoot.renameTo(finalStaging)) throw new IOException("Unable to prepare runtime directory");
                deleteRecursively(staging);
            }

            File backup = new File(runtimeDirectory, ".backup-" + descriptor.getId());
            deleteRecursively(backup);
            if (destination.exists() && !destination.renameTo(backup)) {
                deleteRecursively(finalStaging);
                throw new IOException("Unable to replace existing runtime");
            }
            if (!finalStaging.renameTo(destination)) {
                if (backup.exists()) backup.renameTo(destination);
                deleteRecursively(finalStaging);
                throw new IOException("Unable to activate installed runtime");
            }
            deleteRecursively(backup);
            return destination;
        }
        catch (IOException | RuntimeException e) {
            deleteRecursively(staging);
            deleteRecursively(new File(runtimeDirectory, ".ready-" + descriptor.getId()));
            throw e;
        }
    }

    private static void ensureExecutable(File file, String entryName) throws IOException {
        FileUtils.chmod(file, 0755);
        if (!file.canExecute()) {
            throw new IOException("Unable to set executable permission on " + entryName);
        }
    }

    private static void extractSafely(File archive, File destination) throws IOException {
        List<TarArchiveEntry> links = new ArrayList<>();
        Set<String> names = new HashSet<>();
        try (InputStream compressed = new ZstdCompressorInputStream(new FileInputStream(archive));
             TarArchiveInputStream tar = new TarArchiveInputStream(compressed)) {
            TarArchiveEntry entry;
            byte[] buffer = new byte[32768];
            while ((entry = tar.getNextTarEntry()) != null) {
                String name = entry.getName();
                File output = resolveEntry(destination, name);
                String normalized = output.getCanonicalPath();
                if (!names.add(normalized)) throw new IOException("Duplicate archive entry: " + name);

                if (entry.isSymbolicLink()) {
                    validateLinkTarget(destination, output, entry.getLinkName());
                    links.add(entry);
                    continue;
                }
                if (entry.isLink() || (!entry.isDirectory() && !entry.isFile())) {
                    throw new IOException("Unsupported archive entry type: " + name);
                }

                if (entry.isDirectory()) {
                    if (!output.isDirectory() && !output.mkdirs()) throw new IOException("Unable to create directory: " + name);
                    continue;
                }

                File parent = output.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                    throw new IOException("Unable to create parent directory: " + name);
                }
                try (FileOutputStream out = new FileOutputStream(output)) {
                    int count;
                    while ((count = tar.read(buffer)) != -1) out.write(buffer, 0, count);
                }
                int mode = entry.getMode() & 0777;
                FileUtils.chmod(output, mode == 0 ? 0644 : mode);
            }
        }

        // Create links only after all regular files have been written so archive
        // entries cannot use an earlier symlink as an extraction path.
        for (TarArchiveEntry link : links) {
            File output = resolveEntry(destination, link.getName());
            validateLinkTarget(destination, output, link.getLinkName());
            FileUtils.symlink(link.getLinkName(), output.getAbsolutePath());
            if (!FileUtils.isSymlink(output)) {
                throw new IOException("Unable to create symbolic link: " + link.getName());
            }
        }
    }

    private static File resolveEntry(File root, String entryName) throws IOException {
        if (entryName == null || entryName.isEmpty() || entryName.startsWith("/") ||
                entryName.indexOf((char) 0) >= 0 || entryName.matches("^[A-Za-z]:.*")) {
            throw new IOException("Invalid archive path");
        }
        File output = new File(root, entryName);
        String rootPath = root.getCanonicalPath();
        String outputPath = output.getCanonicalPath();
        if (!outputPath.equals(rootPath) && !outputPath.startsWith(rootPath + File.separator)) {
            throw new IOException("Archive path escapes installation directory");
        }
        return output;
    }

    private static void validateLinkTarget(File root, File link, String target) throws IOException {
        if (target == null || target.isEmpty() || target.startsWith("/") ||
                target.matches("^[A-Za-z]:.*") || target.indexOf((char) 0) >= 0) {
            throw new IOException("Invalid symbolic link target");
        }
        File parent = link.getParentFile();
        File resolved = new File(parent, target);
        String rootPath = root.getCanonicalPath();
        String resolvedPath = resolved.getCanonicalPath();
        if (!resolvedPath.equals(rootPath) && !resolvedPath.startsWith(rootPath + File.separator)) {
            throw new IOException("Symbolic link escapes installation directory");
        }
    }

    private static File findRuntimeRoot(File staging) throws IOException {
        if (new File(staging, "bin/wine").isFile() || new File(staging, "bin/wine64").isFile()) return staging;
        File[] children = staging.listFiles();
        if (children != null && children.length == 1 && children[0].isDirectory() &&
                (new File(children[0], "bin/wine").isFile() || new File(children[0], "bin/wine64").isFile())) {
            return children[0];
        }
        throw new IOException("Unsupported runtime package layout");
    }

    private static boolean checksumMatches(File file, String expected) {
        try (InputStream input = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[32768];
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

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory() && !FileUtils.isSymlink(file)) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        file.delete();
    }
}
