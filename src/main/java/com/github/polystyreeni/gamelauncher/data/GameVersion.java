package com.github.polystyreeni.gamelauncher.data;

import com.github.polystyreeni.gamelauncher.exception.InvalidVersionException;

public record GameVersion(int major, int minor, int subMinor, boolean experimental, int patchVersion) 
    implements Comparable<GameVersion> {

    public static final GameVersion UNINITIALIZED_VERSION = new GameVersion(0, 0, 0, false, 0);

    private static final String LABEL_EXPERIMENTAL = "Experimental";
    private static final String VERSION_DELIMITER = ".";
    private static final String VERSION_DELIMITER_REGEX = "\\.";
    private static final String LABEL_EXPERIMENTAL_SHORT = "E";

    /**
     * Parses version from remote. Expected format: major.minor.subminor.E/S.patchVersion
     * @param versionStr
     * @return
     * @throws InvalidVersionException
     */
    public static GameVersion parse(String versionStr) throws InvalidVersionException {
        try {
            final String[] parts = versionStr.trim().split(VERSION_DELIMITER_REGEX);

            final int major = Integer.parseInt(parts[0]);
            final int minor = Integer.parseInt(parts[1]);
            final int subMinor = Integer.parseInt(parts[2]);

            final boolean experimental = parts.length > 3 && LABEL_EXPERIMENTAL_SHORT.equals(parts[3]);
            final int patchVersion = parts.length > 4 ? Integer.parseInt(parts[4]) : 0;
            return new GameVersion(major, minor, subMinor, experimental, patchVersion);

        } catch (Exception e) {
            throw new InvalidVersionException(e);
        }
    }

    /**
     * Format: major.minor.subMinor(.E/S.patchVersion)
     * @return
     */
    public String toVersionString() {
        return toVersionString(VERSION_DELIMITER, true, false, true);
    }

    /**
     * Creates a directory string for the version. Directory string is used when separate
     * versions are downloaded to their own directories.
     * @return
     */
    public String toDirectoryString() {
        return toVersionString("-", false, false, true);
    }

    /**
     * Format: major.minor.subminor (E/S patchVersion)
     * @return
     */
    public String toDisplayString() {
        return toVersionString(VERSION_DELIMITER, true, true, false);
    }

    private String toVersionString(String delimiter, boolean includePatch, boolean whiteSpaceAdditional, boolean shortLabels) {
        final StringBuilder sb = new StringBuilder();
        sb.append(major).append(VERSION_DELIMITER);
        sb.append(minor).append(VERSION_DELIMITER);
        sb.append(subMinor);
        if (this.experimental) {
            sb.append(whiteSpaceAdditional ? " " : delimiter);
            sb.append(shortLabels ? LABEL_EXPERIMENTAL_SHORT : LABEL_EXPERIMENTAL);
        }

        if (includePatch && this.patchVersion > 0) {
            sb.append(whiteSpaceAdditional ? " " : delimiter);
            sb.append("p").append(patchVersion);
        }

        return sb.toString();
    }

    /**
     * Checks if the two versions are similar enough for direct override. 
     * Version can be overwritten if it's an older patch of the current version.
     * @param thisVersion new version that would overwrite
     * @param toOverwrite current version to overwrite
     * @return true if new version should overwrite old version
     */
    public static boolean shouldOverwrite(GameVersion thisVersion, GameVersion toOverwrite) {
        return thisVersion.major == toOverwrite.minor 
            && thisVersion.minor == toOverwrite.minor 
            && thisVersion.subMinor == toOverwrite.subMinor
            && thisVersion.experimental == toOverwrite.experimental;
    }

    public boolean isNewer(GameVersion other) {
        return compareTo(other) > 0;
    }

    public boolean isPatchOfSameVersion(GameVersion other) {
        if (other == null) {
            return false;
        }

        return this.major == other.major 
            && this.minor == other.minor 
            && this.subMinor == other.subMinor
            && this.experimental == other.experimental
            && this.patchVersion > other.patchVersion;
    }

    @Override
    public int compareTo(GameVersion other) {
        if (other == null) {
            return 1;
        }

        final int majorCompare = Integer.compare(this.major, other.major);
        if (majorCompare != 0) {
            return majorCompare;
        }

        final int minorCompare = Integer.compare(this.minor, other.minor);
        if (minorCompare != 0) {
            return minorCompare;
        }

        final int subMinorCompare = Integer.compare(this.subMinor, other.subMinor);
        if (subMinorCompare != 0) {
            return subMinorCompare;
        }

        final int experimentalCompare = this.experimental == other.experimental 
            ? 0 
            : this.experimental ? 1 : -1;

        if (experimentalCompare != 0) {
            return experimentalCompare;
        }

        return Integer.compare(this.patchVersion, other.patchVersion);
    }
}