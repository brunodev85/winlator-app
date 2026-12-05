package com.winlator.core;

import java.io.File;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Immutable description of an x86_64 Windows compatibility runtime.
 *
 * This class describes runtime packages only; it does not imply that a
 * particular Proton build is compatible with Winlator's Android environment.
 */
public final class RuntimeDescriptor {
    public enum Type {
        WINE,
        PROTON,
        GE_PROTON
    }

    public static final String X86_64 = "x86_64";
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9][a-z0-9._-]{0,63}");
    private static final Pattern PACKAGE_PATTERN = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,127}\\.tzst");
    private static final Pattern SHA256_PATTERN = Pattern.compile("[a-fA-F0-9]{64}");

    private final String id;
    private final String displayName;
    private final Type type;
    private final String architecture;
    private final String packageFileName;
    private final String sha256;
    private final boolean builtIn;

    public RuntimeDescriptor(String id, String displayName, Type type, String architecture,
                             String packageFileName, String sha256, boolean builtIn) {
        if (id == null || !ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("Invalid runtime id");
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("Runtime display name is required");
        }
        if (type == null) throw new IllegalArgumentException("Runtime type is required");
        if (!X86_64.equals(architecture)) {
            throw new IllegalArgumentException("Only x86_64 runtime packages are supported");
        }

        if (builtIn) {
            if (packageFileName != null || sha256 != null) {
                throw new IllegalArgumentException("Built-in runtimes cannot reference external packages");
            }
        }
        else {
            if (packageFileName == null || !PACKAGE_PATTERN.matcher(packageFileName).matches()) {
                throw new IllegalArgumentException("Invalid runtime package filename");
            }
            if (sha256 == null || !SHA256_PATTERN.matcher(sha256).matches()) {
                throw new IllegalArgumentException("A valid SHA-256 checksum is required");
            }
        }

        this.id = id;
        this.displayName = displayName.trim();
        this.type = type;
        this.architecture = architecture;
        this.packageFileName = packageFileName;
        this.sha256 = sha256 != null ? sha256.toLowerCase(Locale.ROOT) : null;
        this.builtIn = builtIn;
    }

    public static RuntimeDescriptor builtInWine() {
        return new RuntimeDescriptor("builtin-wine", "Built-in Wine", Type.WINE,
                X86_64, null, null, true);
    }

    public static Type parseType(String value) {
        if (value == null) throw new IllegalArgumentException("Runtime type is required");
        try {
            return Type.valueOf(value.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported runtime type", e);
        }
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Type getType() { return type; }
    public String getArchitecture() { return architecture; }
    public String getPackageFileName() { return packageFileName; }
    public String getSha256() { return sha256; }
    public boolean isBuiltIn() { return builtIn; }

    public File resolvePackage(File runtimeDirectory) {
        if (builtIn || runtimeDirectory == null || packageFileName == null) return null;
        File candidate = new File(runtimeDirectory, packageFileName);
        try {
            String parent = runtimeDirectory.getCanonicalPath();
            String resolved = candidate.getCanonicalPath();
            if (!resolved.startsWith(parent + File.separator)) return null;
            return candidate;
        }
        catch (Exception e) {
            return null;
        }
    }
}
