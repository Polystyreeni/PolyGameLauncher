package com.github.polystyreeni.gamelauncher.settings;

import java.util.Objects;

import com.github.polystyreeni.gamelauncher.data.GameVersion;

/**
 * POJO for version install.
 */
public class VersionInstall {
    private final GameVersion version;
    private final String installPath;

    public VersionInstall(Builder builder) {
        this.version = builder.version;
        this.installPath = builder.installPath;
    }

    public String getInstallPath() {
        return this.installPath;
    }

    public GameVersion getVersion() {
        return this.version;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.installPath, this.version);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        final VersionInstall other = (VersionInstall) obj;
        return Objects.equals(this.installPath, other.installPath) && Objects.equals(this.version, other.version);
    }

    public static class Builder {
        private GameVersion version;
        private String installPath;

        public Builder() {

        }

        public Builder(GameVersion version, String installPath) {
            withVersion(version).withInstallPath(installPath);
        }

        public GameVersion getVersion() {
            return this.version;
        }

        public Builder withVersion(GameVersion version) {
            this.version = version;
            return this;
        }

        public Builder withInstallPath(String installPath) {
            this.installPath = installPath;
            return this;
        }

        public VersionInstall build() {
            return new VersionInstall(this);
        }
    }
}