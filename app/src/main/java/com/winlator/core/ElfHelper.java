package com.winlator.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public abstract class ElfHelper {
    private static final int ELF_HEADER_SIZE = 24;
    private static final int ELF_CLASS_OFFSET = 4;
    private static final int ELF_DATA_OFFSET = 5;
    private static final int ELF_MACHINE_OFFSET = 18;
    private static final int ELF_CLASS_32 = 1;
    private static final int ELF_CLASS_64 = 2;
    private static final int ELF_DATA_LSB = 1;
    private static final int ELF_DATA_MSB = 2;
    private static final int EM_X86_64 = 62;
    private static final int EM_AARCH64 = 183;

    private static byte[] readHeader(File binFile) {
        if (binFile == null || !binFile.isFile()) return null;
        byte[] header = new byte[ELF_HEADER_SIZE];
        try (InputStream input = new FileInputStream(binFile)) {
            int offset = 0;
            while (offset < header.length) {
                int count = input.read(header, offset, header.length - offset);
                if (count < 0) return null;
                offset += count;
            }
            if ((header[0] & 0xff) != 0x7f || header[1] != 'E' ||
                    header[2] != 'L' || header[3] != 'F') return null;
            if (header[ELF_CLASS_OFFSET] != ELF_CLASS_32 &&
                    header[ELF_CLASS_OFFSET] != ELF_CLASS_64) return null;
            if (header[ELF_DATA_OFFSET] != ELF_DATA_LSB &&
                    header[ELF_DATA_OFFSET] != ELF_DATA_MSB) return null;
            if ((header[6] & 0xff) != 1 || !hasExecutableElfType(header)) return null;
            return header;
        }
        catch (IOException e) {
            return null;
        }
    }

    private static boolean hasExecutableElfType(byte[] header) {
        boolean littleEndian = header[ELF_DATA_OFFSET] == ELF_DATA_LSB;
        int low = header[16] & 0xff;
        int high = header[17] & 0xff;
        int type = littleEndian ? low | (high << 8) : (low << 8) | high;
        if (type != 2 && type != 3) return false;

        long version = 0;
        for (int i = 0; i < 4; i++) {
            int index = littleEndian ? 23 - i : 20 + i;
            version = (version << 8) | (header[index] & 0xff);
        }
        return version == 1;
    }

    private static int getMachine(byte[] header) {
        if (header == null) return -1;
        boolean littleEndian = header[ELF_DATA_OFFSET] == ELF_DATA_LSB;
        int low = header[ELF_MACHINE_OFFSET] & 0xff;
        int high = header[ELF_MACHINE_OFFSET + 1] & 0xff;
        return littleEndian ? low | (high << 8) : (low << 8) | high;
    }

    private static int getEIClass(File binFile) {
        byte[] header = readHeader(binFile);
        return header != null ? header[ELF_CLASS_OFFSET] & 0xff : 0;
    }

    public static boolean is32Bit(File binFile) {
        return getEIClass(binFile) == ELF_CLASS_32;
    }

    /** Checks ELF class only; use an architecture-specific method for runtime validation. */
    public static boolean is64Bit(File binFile) {
        return getEIClass(binFile) == ELF_CLASS_64;
    }

    /** Selects a valid x86_64 Wine entry point, preferring wine64 when usable. */
    public static File findX86_64WineExecutable(File runtimeRoot) {
        if (runtimeRoot == null) return null;
        File wine64 = new File(runtimeRoot, "bin/wine64");
        if (is64BitX86_64(wine64)) return wine64;
        File wine = new File(runtimeRoot, "bin/wine");
        return is64BitX86_64(wine) ? wine : null;
    }

    /** True only for a valid ELF64 executable whose e_machine is EM_X86_64. */
    public static boolean is64BitX86_64(File binFile) {
        byte[] header = readHeader(binFile);
        return header != null && (header[ELF_CLASS_OFFSET] & 0xff) == ELF_CLASS_64 &&
                getMachine(header) == EM_X86_64;
    }

    /** True only for a valid ELF64 executable whose e_machine is EM_AARCH64. */
    public static boolean is64BitArm64(File binFile) {
        byte[] header = readHeader(binFile);
        return header != null && (header[ELF_CLASS_OFFSET] & 0xff) == ELF_CLASS_64 &&
                getMachine(header) == EM_AARCH64;
    }
}
