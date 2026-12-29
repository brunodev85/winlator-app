package com.winlator.container;

import android.graphics.Bitmap;

import com.winlator.core.FileUtils;
import com.winlator.core.ImageUtils;
import com.winlator.core.StringUtils;
import com.winlator.core.WineUtils;
import com.winlator.win32.MSLink;
import com.winlator.xenvironment.RootFS;

import java.io.File;
import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.util.Locale;
import java.util.UUID;

public abstract class ShortcutCreator {
    public enum CreateResult {CREATED, ALREADY_EXISTS, FAILED}

    public static String escapeDesktopExecPath(String dosPath) {
        StringBuilder sb = new StringBuilder(dosPath.length() * 2);
        for (int i = 0; i < dosPath.length(); i++) {
            char c = dosPath.charAt(i);
            if (c == '\\') {
                // unescapeDOSPath runs two backslash passes plus \\ -> \
                sb.append("\\\\\\\\");
            }
            else if (c == ' ' && (i == 0 || dosPath.charAt(i - 1) != '\\')) {
                sb.append("\\\\ ");
            }
            else sb.append(c);
        }
        return sb.toString();
    }

    public static short resolveIconSize(int size) {
        for (int i = Shortcut.ICON_SIZES.length - 1; i >= 0; i--) {
            if (size <= Shortcut.ICON_SIZES[i]) return Shortcut.ICON_SIZES[i];
        }
        return Shortcut.ICON_SIZES[0];
    }

    public static String buildDesktopEntry(String name, String dosPath, String iconName, String wmClass, String execArgs) {
        StringBuilder sb = new StringBuilder();
        sb.append("[Desktop Entry]\n");
        sb.append("Name=").append(name).append("\n");
        sb.append("Exec=env WINEPREFIX=\"").append(RootFS.WINEPREFIX).append("\" wine ")
          .append(escapeDesktopExecPath(dosPath)).append("\n");
        sb.append("Type=Application\n");
        sb.append("StartupNotify=true\n");
        if (iconName != null && !iconName.isEmpty()) {
            sb.append("Icon=").append(iconName).append("\n");
        }
        if (wmClass != null && !wmClass.isEmpty()) {
            sb.append("StartupWMClass=").append(wmClass).append("\n");
        }
        String sanitizedArgs = execArgs != null ? execArgs.replaceAll("[\r\n]+", " ").trim() : "";
        if (!sanitizedArgs.isEmpty()) {
            sb.append("\n[Extra Data]\n");
            sb.append("execArgs=").append(sanitizedArgs).append("\n");
        }
        return sb.toString();
    }

    public static String normalizeDosPath(String dosPath) {
        return dosPath != null ? dosPath.replaceAll("/+", "\\\\") : "";
    }

    public static boolean isValidDosTargetPath(String dosPath) {
        return normalizeDosPath(dosPath).matches("^[A-Za-z]:\\\\.+");
    }

    public static boolean canCreateFromFile(boolean isFile, String path, MSLink.LinkInfo linkInfo) {
        if (!isFile || path == null || path.isEmpty()) return false;
        String extension = FileUtils.getExtension(path).toLowerCase(Locale.ENGLISH);
        if (extension.equals("exe") || extension.equals("bat") || extension.equals("cmd")) return true;
        if (extension.equals("lnk")) {
            return linkInfo != null && !linkInfo.isDirectory && isValidDosTargetPath(linkInfo.targetPath);
        }
        return false;
    }

    static String buildIconName(String exeName) {
        String safeBase = StringUtils.clearReservedChars(FileUtils.getBasename(exeName)).replaceAll("\\s+", "_");
        if (safeBase.isEmpty()) safeBase = "shortcut";
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8) + "_" + safeBase;
    }

    static final class TargetSpec {
        final String dosPath;
        final String execArgs;
        final String iconLocation;
        final int iconIndex;
        final int fileSize;

        TargetSpec(String dosPath, String execArgs, String iconLocation, int iconIndex, int fileSize) {
            this.dosPath = dosPath;
            this.execArgs = execArgs;
            this.iconLocation = iconLocation;
            this.iconIndex = iconIndex;
            this.fileSize = fileSize;
        }
    }

    public static MSLink.LinkInfo extractLinkInfoSafe(File file) {
        // Shell Link Header is fixed at 76 (0x4c) bytes; anything smaller or truncated cannot be valid
        if (file == null || !file.isFile() || file.length() < 0x4c) return null;
        try {
            return MSLink.extractLinkInfo(file);
        }
        catch (BufferUnderflowException | IndexOutOfBoundsException | IllegalArgumentException | NegativeArraySizeException e) {
            return null;
        }
    }

    static TargetSpec resolveTarget(File sourceFile, String nonLinkDosPath, int resolvedLinkFileSize) {
        if (sourceFile == null || !sourceFile.isFile()) return null;
        String extension = FileUtils.getExtension(sourceFile.getName()).toLowerCase(Locale.ENGLISH);
        if (extension.equals("lnk")) {
            MSLink.LinkInfo srcLink = extractLinkInfoSafe(sourceFile);
            if (srcLink == null || srcLink.isDirectory || !isValidDosTargetPath(srcLink.targetPath)) {
                return null;
            }
            String targetDosPath = normalizeDosPath(srcLink.targetPath);
            String iconLocation = (srcLink.iconLocation != null && !srcLink.iconLocation.isEmpty())
                ? srcLink.iconLocation : targetDosPath;
            int iconIndex = srcLink.iconIndex > 0 ? srcLink.iconIndex - 1 : 0;
            return new TargetSpec(targetDosPath, srcLink.arguments, iconLocation, iconIndex, resolvedLinkFileSize);
        }
        if (!isValidDosTargetPath(nonLinkDosPath)) return null;
        String targetDosPath = normalizeDosPath(nonLinkDosPath);
        int fileSize = (int)Math.min(sourceFile.length(), Integer.MAX_VALUE);
        return new TargetSpec(targetDosPath, null, targetDosPath, 0, fileSize);
    }

    private static boolean isSameFile(File a, File b) {
        try {
            return a.getCanonicalFile().equals(b.getCanonicalFile());
        }
        catch (IOException e) {
            return a.getAbsoluteFile().equals(b.getAbsoluteFile());
        }
    }

    public static CreateResult create(Container container, File sourceFile, Bitmap icon) {
        if (container == null || sourceFile == null || !sourceFile.isFile()) return CreateResult.FAILED;

        String extension = FileUtils.getExtension(sourceFile.getName()).toLowerCase(Locale.ENGLISH);
        String nonLinkDosPath = extension.equals("lnk") ? null : WineUtils.unixToDOSPath(sourceFile.getPath(), container);
        TargetSpec spec = resolveTarget(sourceFile, nonLinkDosPath, 0);
        if (spec == null) return CreateResult.FAILED;

        int fileSize = spec.fileSize;
        if (extension.equals("lnk")) {
            File resolvedTarget = new File(WineUtils.dosToUnixPath(spec.dosPath, container));
            if (resolvedTarget.isFile()) fileSize = (int)Math.min(resolvedTarget.length(), Integer.MAX_VALUE);
        }

        File desktopDir = new File(container.getUserDir(), "Desktop");
        File iconsRootDir = new File(container.getRootDir(), ".local/share/icons/hicolor");
        return createAtDesktop(desktopDir, sourceFile, spec.dosPath, spec.execArgs, spec.iconLocation, spec.iconIndex, fileSize, iconsRootDir, icon);
    }

    static synchronized CreateResult createAtDesktop(File desktopDir, File sourceFile, String targetDosPath, String execArgs,
                                                     String iconLocation, int iconIndex, int fileSize, File iconsRootDir, Bitmap icon) {
        if (desktopDir == null || sourceFile == null || !sourceFile.isFile()) return CreateResult.FAILED;

        String shortcutName = StringUtils.clearReservedChars(FileUtils.getBasename(sourceFile.getName())).trim();
        if (shortcutName.isEmpty()) return CreateResult.FAILED;

        if (!isValidDosTargetPath(targetDosPath)) return CreateResult.FAILED;
        targetDosPath = normalizeDosPath(targetDosPath);
        if (!desktopDir.isDirectory() && !desktopDir.mkdirs()) return CreateResult.FAILED;

        File desktopFile = new File(desktopDir, shortcutName + ".desktop");
        if (desktopFile.exists()) return CreateResult.ALREADY_EXISTS;

        File linkFile = new File(desktopDir, shortcutName + ".lnk");
        boolean createdLink = false;
        if (!isSameFile(sourceFile, linkFile)) {
            MSLink.LinkInfo linkInfo = new MSLink.LinkInfo();
            linkInfo.targetPath = targetDosPath;
            linkInfo.arguments = execArgs;
            linkInfo.iconLocation = (iconLocation != null && !iconLocation.isEmpty()) ? iconLocation : targetDosPath;
            linkInfo.iconIndex = iconIndex;
            linkInfo.fileSize = fileSize;
            linkInfo.isDirectory = false;
            if (!MSLink.createFile(linkInfo, linkFile)) return CreateResult.FAILED;
            createdLink = true;
        }

        String exeName = FileUtils.getName(targetDosPath);
        String wmClass = exeName.toLowerCase(Locale.ENGLISH);

        String iconName = null;
        File savedIconFile = null;
        if (icon != null && iconsRootDir != null) {
            short iconSize = resolveIconSize(Math.max(icon.getWidth(), icon.getHeight()));
            File iconsDir = new File(iconsRootDir, iconSize + "x" + iconSize + "/apps");
            if (iconsDir.isDirectory() || iconsDir.mkdirs()) {
                String candidateName = buildIconName(exeName);
                File candidateFile = new File(iconsDir, candidateName + ".png");
                if (ImageUtils.save(icon, candidateFile, Bitmap.CompressFormat.PNG, 100)) {
                    iconName = candidateName;
                    savedIconFile = candidateFile;
                }
            }
        }

        String content = buildDesktopEntry(shortcutName, targetDosPath, iconName, wmClass, execArgs);
        if (!FileUtils.writeString(desktopFile, content)) {
            if (createdLink) linkFile.delete();
            if (savedIconFile != null) savedIconFile.delete();
            return CreateResult.FAILED;
        }
        return CreateResult.CREATED;
    }
}
