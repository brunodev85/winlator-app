package com.winlator.xenvironment;

import android.content.Context;

import androidx.annotation.NonNull;

import com.winlator.core.FileUtils;
import com.winlator.core.ElfHelper;
import com.winlator.core.RuntimeDescriptor;
import com.winlator.core.RuntimeManager;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class RootFS {
    public static final String USER = "xuser";
    public static final String HOME_PATH = "/home/"+USER;
    public static final String USER_CACHE_PATH = "/home/"+USER+"/.cache";
    public static final String USER_CONFIG_PATH = "/home/"+USER+"/.config";
    public static final String WINEPREFIX = "/home/"+USER+"/.wine";
    private final File rootDir;
    private String winePath = "/opt/wine";

    private RootFS(File rootDir) {
        this.rootDir = rootDir;
    }

    public static RootFS find(Context context) {
        File legacyDir = new File(context.getFilesDir(), "imagefs");
        File rootDir = new File(context.getFilesDir(), "rootfs");
        if (legacyDir.isDirectory()) legacyDir.renameTo(rootDir);

        RootFS rootFS = new RootFS(rootDir);
        rootFS.resolveActiveContainerRuntime();
        return rootFS;
    }

    /**
     * Selects an already-installed standalone Wine runtime for the active
     * container. Missing, invalid, and unsupported runtimes keep built-in Wine.
     */
    private void resolveActiveContainerRuntime() {
        File activeHome = new File(rootDir, HOME_PATH);
        if (!activeHome.exists()) return;

        try {
            File containerConfig = new File(activeHome.getCanonicalFile(), ".container");
            if (!containerConfig.isFile()) return;

            JSONObject config = new JSONObject(FileUtils.readString(containerConfig));
            String runtimeId = config.optString("runtimeId", "builtin-wine");
            if ("builtin-wine".equals(runtimeId)) return;

            File runtimeDirectory = new File(getInstalledWineDir(), "runtimes");
            RuntimeDescriptor descriptor = new RuntimeManager(runtimeDirectory).getRuntime(runtimeId);
            if (descriptor.isBuiltIn() || descriptor.getType() != RuntimeDescriptor.Type.WINE) return;

            File installedRuntime = new File(runtimeDirectory, descriptor.getId());
            File wine = new File(installedRuntime, "bin/wine");
            File wine64 = new File(installedRuntime, "bin/wine64");
            // Prefer wine64 only when it is itself a valid x86_64 ELF executable.
            File executable = wine64.isFile() && ElfHelper.is64BitX86_64(wine64) ? wine64 : wine;
            File prefixTemplate = new File(installedRuntime, "container-pattern.tzst");
            if (executable.isFile() && executable.canExecute() && ElfHelper.is64BitX86_64(executable) &&
                    prefixTemplate.isFile() && prefixTemplate.length() > 0) {
                setWinePath(installedRuntime.getPath());
            }
        }
        catch (Exception e) {
            // Invalid container metadata must never prevent built-in Wine startup.
        }
    }

    public File getRootDir() {
        return rootDir;
    }

    public boolean isValid() {
        return rootDir.isDirectory() && getRFSVersionFile().exists();
    }

    public int getVersion() {
        File rfsVersionFile = getRFSVersionFile();
        return rfsVersionFile.exists() ? Integer.parseInt(FileUtils.readLines(rfsVersionFile).get(0)) : 0;
    }

    public String getFormattedVersion() {
        return String.format(Locale.ENGLISH, "%.1f", (float)getVersion());
    }

    public void createRFSVersionFile(int version) {
        getImageInfoDir().mkdirs();
        File file = getRFSVersionFile();
        try {
            file.createNewFile();
            FileUtils.writeString(file, String.valueOf(version));
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getWinePath() {
        return winePath;
    }

    public void setWinePath(String winePath) {
        this.winePath = FileUtils.toRelativePath(rootDir.getPath(), winePath);
    }

    private File getImageInfoDir() {
        return new File(rootDir, ".winlator");
    }

    public File getRFSVersionFile() {
        return new File(getImageInfoDir(), ".rfs_version");
    }

    public File getInstalledWineDir() {
        return new File(rootDir, "/opt/installed-wine");
    }

    public File getTmpDir() {
        return new File(rootDir, "/tmp");
    }

    public File getLibDir() {
        return new File(rootDir, "/usr/lib");
    }

    @NonNull
    @Override
    public String toString() {
        return rootDir.getPath();
    }

    public static String getDosUserCachePath() {
        return "Z:"+USER_CACHE_PATH.replace("/", "\\");
    }

    public static String getDosUserConfigPath() {
        return "Z:"+USER_CONFIG_PATH.replace("/", "\\");
    }
}
