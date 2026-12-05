package com.winlator.core;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Imports x86_64 Proton WCP packages without treating them as standalone Wine
 * .tzst packages. The WCP and its nested prefix pack are both XZ-compressed TAR.
 *
 * This class only installs and validates the runtime payload. Container-prefix
 * creation and Proton launch-environment activation are separate integration
 * steps and must not be inferred from a successful import.
 */
public final class ProtonPackageInstaller {
    private static final String PROFILE_FILE = "profile.json";
    private static final String PREFIX_PACK = "prefixPack.txz";
    private static final long MAX_PROFILE_SIZE = 1024 * 1024;
    private static final int BUFFER_SIZE = 32768;
    private static final int MAX_ARCHIVE_ENTRIES = 250000;
    private static final long MAX_UNPACKED_BYTES = 2L * 1024 * 1024 * 1024;

    private ProtonPackageInstaller() {}

    /**
     * Installs a WCP into <runtimeDirectory>/opt/<id>.
     *
     * @param sourcePackage selected WCP file
     * @param id stable runtime identifier (lowercase ASCII)
     * @param expectedSha256 trusted SHA-256 supplied by the package catalog
     * @param runtimeDirectory directory containing installed runtime data
     */
    public static File install(File sourcePackage, String id, String expectedSha256,
                              File runtimeDirectory) throws IOException {
        validateArguments(sourcePackage, id, expectedSha256, runtimeDirectory);
        if (!runtimeDirectory.isDirectory() && !runtimeDirectory.mkdirs()) {
            throw new IOException("Unable to create runtime directory: " + runtimeDirectory.getAbsolutePath());
        }
        if (!runtimeDirectory.isDirectory() || FileUtils.isSymlink(runtimeDirectory)) {
            throw new IOException("Runtime path is not a writable directory: " + runtimeDirectory.getAbsolutePath());
        }

        File optDirectory = new File(runtimeDirectory, "opt");
        if (!optDirectory.isDirectory() && !optDirectory.mkdirs()) {
            throw new IOException("Unable to create Proton runtime directory: " + optDirectory.getAbsolutePath());
        }
        if (!optDirectory.isDirectory() || FileUtils.isSymlink(optDirectory) || !optDirectory.canWrite()) {
            throw new IOException("Proton runtime directory is not writable: " + optDirectory.getAbsolutePath());
        }

        File destination = new File(optDirectory, id);
        if (destination.exists()) throw new IOException("Proton runtime is already installed");

        if (!sha256Matches(sourcePackage, expectedSha256)) {
            throw new IOException("WCP SHA-256 checksum mismatch");
        }

        // Use a unique staging path so an undeletable remnant from a previous
        // interrupted import cannot block every subsequent installation.
        String installToken = Long.toHexString(System.nanoTime()) + "-" + Thread.currentThread().getId();
        File staging = new File(optDirectory, ".staging-" + id + "-" + installToken);
        File readyDirectory = new File(optDirectory, ".ready-" + id + "-" + installToken);
        if (!staging.mkdir() || !staging.isDirectory()) {
            throw new IOException("Unable to create Proton staging directory: " +
                    staging.getAbsolutePath() + " (parent writable=" + optDirectory.canWrite() + ")");
        }

        try {
            extractXzTarSafely(sourcePackage, staging);
            File runtimeRoot = findRuntimeRoot(staging);
            validateProfile(new File(runtimeRoot, PROFILE_FILE));
            validateRuntimePayload(runtimeRoot);

            File prefixPack = new File(runtimeRoot, PREFIX_PACK);
            validatePrefixPack(prefixPack);

            File finalStaging = staging;
            if (!runtimeRoot.equals(staging)) {
                finalStaging = readyDirectory;
                if (!runtimeRoot.renameTo(finalStaging)) {
                    throw new IOException("Unable to prepare Proton runtime directory");
                }
                deleteRecursively(staging);
            }

            if (!finalStaging.renameTo(destination)) {
                deleteRecursively(finalStaging);
                throw new IOException("Unable to activate Proton runtime");
            }
            return destination;
        }
        catch (IOException | RuntimeException e) {
            deleteRecursively(staging);
            deleteRecursively(readyDirectory);
            throw e;
        }
    }

    private static void validateArguments(File source, String id, String checksum,
                                          File runtimeDirectory) throws IOException {
        if (source == null || !source.isFile() || runtimeDirectory == null) {
            throw new IllegalArgumentException("WCP package and destination are required");
        }
        if (id == null || !id.matches("[a-z0-9][a-z0-9._-]{0,63}")) {
            throw new IOException("Invalid Proton runtime identifier");
        }
        if (checksum == null || !checksum.matches("(?i)[0-9a-f]{64}")) {
            throw new IOException("A trusted SHA-256 checksum is required");
        }
    }

    /** Returns true only for a fully validated installed x86_64 Proton runtime. */
    public static boolean isValidInstalledRuntime(File runtimeRoot) {
        if (runtimeRoot == null || !runtimeRoot.isDirectory() || FileUtils.isSymlink(runtimeRoot)) return false;
        try {
            validateProfile(new File(runtimeRoot, PROFILE_FILE));
            File bin = new File(runtimeRoot, "bin");
            File lib = new File(runtimeRoot, "lib");
            File wine = new File(bin, "wine");
            File wine64 = new File(bin, "wine64");
            File prefixPack = new File(runtimeRoot, PREFIX_PACK);
            if (!bin.isDirectory() || !lib.isDirectory() ||
                    !prefixPack.isFile() || prefixPack.length() == 0) return false;
            boolean validWine = wine.isFile() && wine.canExecute() && ElfHelper.is64BitX86_64(wine);
            boolean validWine64 = wine64.isFile() && wine64.canExecute() && ElfHelper.is64BitX86_64(wine64);
            // The nested prefix archive is fully checked during import and before prefix extraction.
            // Do not decompress a potentially large archive every time RootFS is initialized.
            return validWine || validWine64;
        }
        catch (IOException | RuntimeException e) {
            return false;
        }
    }

    private static void validateProfile(File profileFile) throws IOException {
        if (!profileFile.isFile() || profileFile.length() <= 0 ||
                profileFile.length() > MAX_PROFILE_SIZE) {
            throw new IOException("WCP profile.json is missing or invalid");
        }

        byte[] bytes = new byte[(int) profileFile.length()];
        try (InputStream input = new FileInputStream(profileFile)) {
            int offset = 0;
            while (offset < bytes.length) {
                int count = input.read(bytes, offset, bytes.length - offset);
                if (count < 0) throw new IOException("Incomplete WCP profile.json");
                offset += count;
            }
        }

        try {
            JSONObject profile = new JSONObject(new String(bytes, "UTF-8"));
            JSONObject wine = profile.optJSONObject("wine");
            String type = profile.optString("type", "");
            String versionName = profile.optString("versionName", "");
            if (!"Proton".equalsIgnoreCase(type) || wine == null ||
                    !versionName.toLowerCase(java.util.Locale.ROOT).contains("x86_64") ||
                    !"bin".equals(wine.optString("binPath", "")) ||
                    !"lib".equals(wine.optString("libPath", "")) ||
                    !PREFIX_PACK.equals(wine.optString("prefixPack", ""))) {
                throw new IOException("Unsupported WCP profile; expected x86_64 Proton with bin/lib/prefixPack.txz");
            }
            int versionCode = profile.optInt("versionCode", -1);
            if (versionCode != 3) {
                throw new IOException("Unsupported Proton WCP profile versionCode: " + versionCode);
            }
        }
        catch (JSONException e) {
            throw new IOException("Malformed WCP profile.json", e);
        }
    }

    private static void validateRuntimePayload(File root) throws IOException {
        File bin = new File(root, "bin");
        File lib = new File(root, "lib");
        if (!bin.isDirectory() || !lib.isDirectory()) {
            throw new IOException("WCP must contain bin/ and lib/ directories");
        }

        File wine = new File(bin, "wine");
        File wine64 = new File(bin, "wine64");
        if (!wine.isFile() && !wine64.isFile()) {
            throw new IOException("WCP does not contain bin/wine or bin/wine64");
        }
        if (wine.isFile()) makeExecutable(wine, "bin/wine");
        if (wine64.isFile()) makeExecutable(wine64, "bin/wine64");

        // Validate the actual Wine entrypoints, not an unrelated helper ELF elsewhere in bin/.
        boolean validWine = wine.isFile() && ElfHelper.is64BitX86_64(wine);
        boolean validWine64 = wine64.isFile() && ElfHelper.is64BitX86_64(wine64);
        if (!validWine && !validWine64) {
            throw new IOException("WCP must contain an x86_64 ELF bin/wine or bin/wine64 entrypoint");
        }
    }

    private static boolean containsX86_64Elf(File directory) {
        File[] children = directory.listFiles();
        if (children == null) return false;
        for (File child : children) {
            if (child.isDirectory() && !FileUtils.isSymlink(child)) {
                if (containsX86_64Elf(child)) return true;
            }
            else if (child.isFile() && ElfHelper.is64BitX86_64(child)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a container prefix from the installed Proton runtime and copies
     * that runtime's PE DLLs into the prefix, matching the x86_64 upstream layout.
     * This method is intentionally not wired into runtime selection until the
     * Proton launch adapter is implemented.
     */
    public static void installContainerPrefix(File runtimeRoot, File containerDir) throws IOException {
        if (runtimeRoot == null || containerDir == null || !runtimeRoot.isDirectory()) {
            throw new IOException("Installed Proton runtime and container directory are required");
        }
        File prefixPack = new File(runtimeRoot, PREFIX_PACK);
        validatePrefixPack(prefixPack);
        if (!containerDir.exists() && !containerDir.mkdirs()) {
            throw new IOException("Unable to create container directory");
        }
        if (!containerDir.isDirectory() || FileUtils.isSymlink(containerDir)) {
            throw new IOException("Container path must be a real directory");
        }
        File[] existingEntries = containerDir.listFiles();
        if (existingEntries == null || existingEntries.length != 0) {
            throw new IOException("Proton prefix can only be installed into an empty container directory");
        }

        extractXzTarSafely(prefixPack, containerDir);
        File windowsDir = new File(containerDir, ".wine/drive_c/windows");
        copyRuntimeDlls(new File(runtimeRoot, "lib/wine/x86_64-windows"),
                new File(windowsDir, "system32"));
        copyRuntimeDlls(new File(runtimeRoot, "lib/wine/i386-windows"),
                new File(windowsDir, "syswow64"));
    }

    private static void copyRuntimeDlls(File sourceDirectory, File destinationDirectory) throws IOException {
        if (!sourceDirectory.isDirectory()) {
            throw new IOException("Missing Proton PE runtime directory: " + sourceDirectory.getPath());
        }
        if (!destinationDirectory.isDirectory() && !destinationDirectory.mkdirs()) {
            throw new IOException("Unable to create Windows prefix directory: " + destinationDirectory.getPath());
        }

        File staleIcu = new File(destinationDirectory, "icu.dll");
        if (staleIcu.exists() && !FileUtils.delete(staleIcu)) {
            throw new IOException("Unable to remove incompatible prefix icu.dll");
        }

        File[] files = sourceDirectory.listFiles();
        if (files == null) throw new IOException("Unable to read Proton PE runtime directory");
        for (File source : files) {
            if (!source.isFile() || FileUtils.isSymlink(source)) continue;
            String name = source.getName();
            if ("tabtip.exe".equalsIgnoreCase(name) || "icu.dll".equalsIgnoreCase(name)) continue;

            File destination = new File(destinationDirectory, name);
            if (destination.exists()) continue;
            if (!FileUtils.copy(source, destination)) {
                throw new IOException("Unable to copy Proton runtime file: " + name);
            }
        }
    }

    private static void validatePrefixPack(File prefixPack) throws IOException {
        if (!prefixPack.isFile() || prefixPack.length() == 0) {
            throw new IOException("WCP prefixPack.txz is missing or empty");
        }

        Set<String> names = new HashSet<>();
        long totalBytes = 0;
        int entryCount = 0;
        try (InputStream compressed = new XZCompressorInputStream(new FileInputStream(prefixPack));
             TarArchiveInputStream tar = new TarArchiveInputStream(compressed)) {
            TarArchiveEntry entry;
            byte[] buffer = new byte[BUFFER_SIZE];
            while ((entry = tar.getNextTarEntry()) != null) {
                if (++entryCount > MAX_ARCHIVE_ENTRIES) {
                    throw new IOException("Prefix pack contains too many entries");
                }
                validateArchiveName(entry.getName());
                if (!names.add(entry.getName())) {
                    throw new IOException("Duplicate prefix-pack entry: " + entry.getName());
                }
                if (entry.isLink() && !entry.isSymbolicLink()) {
                    throw new IOException("Hard links are not supported in prefix packs");
                }
                if (!entry.isDirectory() && !entry.isFile() && !entry.isSymbolicLink()) {
                    throw new IOException("Unsupported prefix-pack entry type");
                }
                if (entry.isSymbolicLink()) {
                    validateRelativeLink(entry.getName(), entry.getLinkName());
                }
                int count;
                while ((count = tar.read(buffer)) != -1) {
                    totalBytes += count;
                    if (totalBytes > MAX_UNPACKED_BYTES) {
                        throw new IOException("Prefix pack expands beyond the safety limit");
                    }
                }
            }
            if (entryCount == 0) throw new IOException("Prefix pack TAR is empty");
        }
    }

    private static void extractXzTarSafely(File archive, File destination) throws IOException {
        List<TarArchiveEntry> symbolicLinks = new ArrayList<>();
        Set<String> names = new HashSet<>();
        long totalBytes = 0;
        int entryCount = 0;
        try (InputStream compressed = new XZCompressorInputStream(new FileInputStream(archive));
             TarArchiveInputStream tar = new TarArchiveInputStream(compressed)) {
            TarArchiveEntry entry;
            byte[] buffer = new byte[BUFFER_SIZE];
            while ((entry = tar.getNextTarEntry()) != null) {
                if (++entryCount > MAX_ARCHIVE_ENTRIES) {
                    throw new IOException("WCP contains too many entries");
                }
                String name = entry.getName();
                validateArchiveName(name);
                File output = resolveEntry(destination, name);
                String normalized = output.getCanonicalPath();
                if (!names.add(normalized)) throw new IOException("Duplicate WCP entry: " + name);

                if (entry.isSymbolicLink()) {
                    validateRelativeLink(name, entry.getLinkName());
                    symbolicLinks.add(entry);
                    continue;
                }
                if (entry.isLink() || (!entry.isDirectory() && !entry.isFile())) {
                    throw new IOException("Unsupported WCP archive entry type: " + name);
                }
                if (entry.isDirectory()) {
                    if (!output.isDirectory() && !output.mkdirs()) {
                        throw new IOException("Unable to create WCP directory: " + name);
                    }
                    continue;
                }

                File parent = output.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                    throw new IOException("Unable to create WCP parent directory: " + name);
                }
                try (FileOutputStream out = new FileOutputStream(output)) {
                    int count;
                    while ((count = tar.read(buffer)) != -1) {
                        totalBytes += count;
                        if (totalBytes > MAX_UNPACKED_BYTES) {
                            throw new IOException("WCP expands beyond the safety limit");
                        }
                        out.write(buffer, 0, count);
                    }
                    out.getFD().sync();
                }
                int mode = entry.getMode() & 0777;
                int safeMode = mode == 0 ? 0644 : mode;
                output.setReadable((safeMode & 0444) != 0, false);
                output.setWritable((safeMode & 0222) != 0, false);
                output.setExecutable((safeMode & 0111) != 0, false);
            }
        }

        // Create links only after regular files so archive links cannot redirect extraction.
        for (TarArchiveEntry link : symbolicLinks) {
            File output = resolveEntry(destination, link.getName());
            validateRelativeLink(link.getName(), link.getLinkName());
            FileUtils.symlink(link.getLinkName(), output.getAbsolutePath());
            if (!FileUtils.isSymlink(output)) {
                throw new IOException("Unable to create WCP symbolic link: " + link.getName());
            }
        }
    }

    private static File findRuntimeRoot(File staging) throws IOException {
        if (new File(staging, PROFILE_FILE).isFile()) return staging;
        File[] children = staging.listFiles();
        if (children != null && children.length == 1 && children[0].isDirectory() &&
                new File(children[0], PROFILE_FILE).isFile()) return children[0];
        throw new IOException("Unsupported WCP archive layout");
    }

    private static File resolveEntry(File root, String name) throws IOException {
        File output = new File(root, name);
        String rootPath = root.getCanonicalPath();
        String outputPath = output.getCanonicalPath();
        if (!outputPath.equals(rootPath) && !outputPath.startsWith(rootPath + File.separator)) {
            throw new IOException("WCP entry escapes staging directory");
        }
        return output;
    }

    static void validateArchiveName(String name) throws IOException {
        if (name == null || name.isEmpty() || name.startsWith("/") ||
                name.indexOf((char) 0) >= 0 || name.matches("^[A-Za-z]:.*")) {
            throw new IOException("Invalid WCP archive path");
        }
        String normalized = name.replace('\\', '/');
        String[] parts = normalized.split("/");
        for (String part : parts) {
            if ("..".equals(part)) throw new IOException("WCP archive path traversal detected");
        }
    }

    static void validateRelativeLink(String name, String target) throws IOException {
        // Wine prefixes conventionally map Z: to the runtime-visible filesystem root.
        // Permit only this exact link; arbitrary absolute links remain rejected.
        String normalizedName = name == null ? "" : name.replace('\\\\', '/');
        if (".wine/dosdevices/z:".equals(normalizedName) && "/".equals(target)) {
            return;
        }
        if (target == null || target.isEmpty() || target.startsWith("/") ||
                target.matches("^[A-Za-z]:.*") || target.indexOf((char) 0) >= 0) {
            throw new IOException("Invalid WCP symbolic link: entry=" + name + ", target=" + target);
        }
        File parent = new File(name).getParentFile();
        File resolved = new File(parent == null ? new File(".") : parent, target);
        String path = resolved.toPath().normalize().toString();
        if (path.equals("..") || path.startsWith(".." + File.separator)) {
            throw new IOException("WCP symbolic link escapes runtime directory");
        }
    }

    private static void makeExecutable(File file, String name) throws IOException {
        file.setExecutable(true, false);
        if (!file.canExecute()) throw new IOException("Unable to set executable permission on " + name);
    }

    private static boolean sha256Matches(File file, String expected) throws IOException {
        try (InputStream input = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[BUFFER_SIZE];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
            StringBuilder actual = new StringBuilder(64);
            for (byte value : digest.digest()) actual.append(String.format("%02x", value & 0xff));
            return actual.toString().equalsIgnoreCase(expected);
        }
        catch (NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 is unavailable", e);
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
