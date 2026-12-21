package com.winlator.core;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.winlator.xenvironment.RootFS;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WineInfo implements Parcelable {
    public static final String MAIN_WINE_VERSION = "10.10";
    public static final WineInfo MAIN_WINE_INFO = new WineInfo(MAIN_WINE_VERSION);
    private static final Pattern pattern = Pattern.compile("^wine\\-([0-9\\.]+)\\-?([a-z0-9\\.]+)?\\-?(x86|x86_64)?$", Pattern.CASE_INSENSITIVE);
    public final String version;
    public final String subversion;
    public final String path;
    public boolean generateWineprefix = false;

    public WineInfo(String version) {
        this(version, null, null);
    }

    private WineInfo(Parcel in) {
        this(in.readString(), in.readString(), in.readString());
    }

    public WineInfo(String version, String subversion, String path) {
        this.version = version;
        this.subversion = subversion != null && !subversion.isEmpty() ? subversion : null;
        this.path = path;
    }

    public String identifier() {
        return "wine-"+fullVersion()+(this == MAIN_WINE_INFO ? "-custom" : "");
    }

    public String fullVersion() {
        return version+(subversion != null ? "-"+subversion : "");
    }

    public String loaderName() {
        if (this == MAIN_WINE_INFO || path == null) return "wine";
        File wineBin64 = new File(path, "bin/wine64");
        return wineBin64.isFile() ? "wine64" : "wine";
    }

    @NonNull
    @Override
    public String toString() {
        String suffix = "";
        if (subversion != null) {
            suffix = " ("+Character.toUpperCase(subversion.charAt(0))+subversion.substring(1)+")";
        }
        else if (this == MAIN_WINE_INFO) {
            suffix = " (Custom)";
        }
        return "Wine "+version+suffix;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<WineInfo> CREATOR = new Parcelable.Creator<WineInfo>() {
        public WineInfo createFromParcel(Parcel in) {
            return new WineInfo(in);
        }

        public WineInfo[] newArray(int size) {
            return new WineInfo[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(version);
        dest.writeString(subversion);
        dest.writeString(path);
    }

    @NonNull
    public static WineInfo fromIdentifier(Context context, String identifier) {
        if (identifier.equals(MAIN_WINE_INFO.identifier())) return MAIN_WINE_INFO;
        Matcher matcher = pattern.matcher(identifier);
        if (matcher.find()) {
            File installedWineDir = RootFS.find(context).getInstalledWineDir();
            String path = (new File(installedWineDir, identifier)).getPath();
            return new WineInfo(matcher.group(1), matcher.group(2), path);
        }
        else return MAIN_WINE_INFO;
    }

    public static WineInfo fromIdentifier(String identifier, String path) {
        Matcher matcher = pattern.matcher(identifier);
        return matcher.find() ? new WineInfo(matcher.group(1), matcher.group(2), path) : null;
    }

    public static boolean isMainWineVersion(String wineVersion) {
        return wineVersion == null || wineVersion.equals(MAIN_WINE_INFO.identifier());
    }
}
