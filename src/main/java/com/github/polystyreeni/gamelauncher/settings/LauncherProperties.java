package com.github.polystyreeni.gamelauncher.settings;

import java.util.List;
import java.util.Objects;

import com.github.polystyreeni.gamelauncher.log.Logger;

/**
 * POJO for launcher properties files.
 */
public class LauncherProperties {
    private final List<DownloadProperty> remoteLinks;
    private final String launchPath;
    private final String savePath;
    private final String configPath;
    private final Logger.LogLevel logLevel;

    private LauncherProperties(Builder builder) {
        this.remoteLinks = builder.remoteLinks.stream().map(DownloadProperty.Builder::build).toList();
        this.launchPath = builder.launchPath;
        this.savePath = builder.savePath;
        this.configPath = builder.configPath;
        this.logLevel = builder.logLevel;
    }

    public List<DownloadProperty> getRemoteLinks() {
        return this.remoteLinks;
    }

    public String getLaunchPath() {
        return this.launchPath;
    }

    public String getSavePath() {
        return this.savePath;
    }

    public String getConfigPath() {
        return this.configPath;
    }

    public Logger.LogLevel getLogLevel() {
        return this.logLevel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.remoteLinks, this.launchPath, this.savePath, 
            this.configPath, this.logLevel);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        LauncherProperties other = (LauncherProperties) obj;
        return Objects.equals(this.remoteLinks, other.remoteLinks) 
            && Objects.equals(this.launchPath, other.launchPath)
            && Objects.equals(this.savePath, other.savePath)
            && Objects.equals(this.configPath, other.configPath)
            && this.logLevel == other.logLevel;
    }

    public static class Builder {
        private List<DownloadProperty.Builder> remoteLinks;
        private String launchPath;
        private String savePath;
        private String configPath;
        private Logger.LogLevel logLevel;

        public Builder setRemoteLinks(List<DownloadProperty.Builder> remoteLinks) {
            this.remoteLinks = remoteLinks;
            return this;
        }

        public Builder withLaunchPath(String launchPath) {
            this.launchPath = Objects.requireNonNull(launchPath);
            return this;
        }

        public Builder withSavePath(String savePath) {
            this.savePath = savePath;
            return this;
        }

        public Builder withConfigPath(String configPath) {
            this.configPath = configPath;
            return this;
        }

        public Builder withRemoteLink(DownloadProperty.Builder link) {
            this.remoteLinks.add(link);
            return this;
        }

        public Builder withLogLevel(Logger.LogLevel logLevel) {
            this.logLevel = logLevel;
            return this;
        }

        public List<DownloadProperty.Builder> getRemoteLinks() {
            return this.remoteLinks;
        }

        public LauncherProperties build() {
            return new LauncherProperties(this);
        }
    }
}