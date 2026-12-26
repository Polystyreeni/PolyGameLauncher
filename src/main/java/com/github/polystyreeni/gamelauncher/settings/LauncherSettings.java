package com.github.polystyreeni.gamelauncher.settings;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.log.Logger;

/**
 * POJO for launcher application settings.
 */
public class LauncherSettings {
    private final String downloadPath;
    private final boolean separateDownloads;
    private final boolean transferSavesFromOld;
    private final boolean clearSavesOnVersionOverwrite;
    private final List<VersionInstall> versionInstalls;
    private final GameVersion activeVersion;

    private LauncherSettings(Builder builder) {
        this.downloadPath = Objects.requireNonNull(builder.downloadPath);
        this.separateDownloads = builder.separateDownloads;
        this.transferSavesFromOld = builder.separateDownloads && builder.transferSavesFromOld;
        this.clearSavesOnVersionOverwrite = !builder.separateDownloads && builder.clearSavesOnVersionOverwrite;

        // Clear version installs which no longer exist
        this.versionInstalls = builder.versionInstalls.stream()
            .map(VersionInstall.Builder::build)
            .filter(this::installExists)
            .toList();

        this.activeVersion = getLatestValidVersion(builder.activeVersion, this.versionInstalls);
    }

    public String getDownloadPath() {
        return this.downloadPath;
    }

    public boolean isSeparateDownloads() {
        return this.separateDownloads;
    }

    public boolean isTransferSavesFromOld() {
        return this.transferSavesFromOld;
    }

    public boolean clearSavesOnVersionOverride() {
        return this.clearSavesOnVersionOverwrite;
    }

    public GameVersion getActiveVersion() {
        return this.activeVersion;
    }

    public List<VersionInstall> getVersionInstalls() {
        return this.versionInstalls;
    }

    private boolean installExists(VersionInstall install) {
        try {
            final Path path = Path.of(install.getInstallPath()).toAbsolutePath();
            final boolean exists = Files.exists(path);
            Logger.getInstance().debug("Path {0} exists: {1}", install.getInstallPath(), exists);
            return exists;
        } catch (Exception e) {
            return false;
        }
    }

    private static GameVersion getLatestValidVersion(GameVersion requestedActiveVersion,
        List<VersionInstall> versionInstalls) {
        if (requestedActiveVersion == null) {
            // First launch, return without error
            return null;
        }
        // Check if active version exists and if it doesn't, automatically activate latest found version.
        GameVersion latestInstalled = null;
        for (VersionInstall install : versionInstalls) {
            if (install.getVersion().equals(requestedActiveVersion)) {
                // Version exists
                return requestedActiveVersion;
            } else {
                if (latestInstalled == null || install.getVersion().isNewer(latestInstalled)) {
                    latestInstalled = install.getVersion();
                }
            }
        }

        Logger.getInstance().warn("Active game version has been uninstalled, switched active version to {0}", latestInstalled);
        return latestInstalled;
    }

    public static class Builder {
        private String downloadPath;
        private boolean separateDownloads;
        private boolean transferSavesFromOld;
        private boolean clearSavesOnVersionOverwrite;
        private List<VersionInstall.Builder> versionInstalls = new ArrayList<>();
        private GameVersion activeVersion;

        public Builder() {
            // Empty constructor
        }

        public Builder(LauncherSettings settings) {
            withDownloadPath(settings.downloadPath)
                .withSeparateDownloads(settings.separateDownloads)
                .withTransferSavesFromOld(settings.transferSavesFromOld)
                .withClearSavesOnVersionOverwrite(settings.clearSavesOnVersionOverwrite)
                .withActiveVersion(settings.activeVersion);
        settings.versionInstalls.stream().map(install -> {
                return new VersionInstall.Builder()
                    .withVersion(install.getVersion())
                    .withInstallPath(install.getInstallPath());
            }).forEach(versionBuilder -> addVersionInstall(versionBuilder));
        }

        /**
         * Creates a builder with default values.
         * @return builder with default values
         */
        public static Builder defaults() {
            return new Builder()
                .withDownloadPath(Path.of("").toAbsolutePath().toString())
                .withSeparateDownloads(false)
                .withTransferSavesFromOld(false)
                .withClearSavesOnVersionOverwrite(false)
                .withActiveVersion(null);
        }

        public Builder withDownloadPath(String downloadPath) {
            this.downloadPath = Objects.requireNonNull(downloadPath);
            return this;
        }

        public Builder withSeparateDownloads(boolean separateDownloads) {
            this.separateDownloads = separateDownloads;
            return this;
        }

        public Builder withTransferSavesFromOld(boolean transferSavesFromOld) {
            this.transferSavesFromOld = transferSavesFromOld;
            return this;
        }

        public Builder withClearSavesOnVersionOverwrite(boolean clearSavesOnVersionOverwrite) {
            this.clearSavesOnVersionOverwrite = clearSavesOnVersionOverwrite;
            return this;
        }

        public Builder addVersionInstall(VersionInstall.Builder versionInstall) {
            this.versionInstalls.add(versionInstall);
            return this;
        }

        public Builder withActiveVersion(GameVersion version) {
            this.activeVersion = version;
            return this;
        }

        public Builder withVersionsRemoved(List<GameVersion> toRemove) {
            this.versionInstalls.removeIf(vi -> toRemove.contains(vi.getVersion()));
            return this;
        }

        public List<VersionInstall.Builder> getVersionInstalls() {
            return this.versionInstalls;
        }

        public boolean settingsEqual(LauncherSettings settings) {
            return Objects.equals(this.downloadPath, settings.getDownloadPath())
                && this.separateDownloads == settings.isSeparateDownloads()
                && this.clearSavesOnVersionOverwrite == settings.clearSavesOnVersionOverride()
                && this.transferSavesFromOld == settings.isTransferSavesFromOld();
        }

        public LauncherSettings build() {
            return new LauncherSettings(this);
        }
    }
}