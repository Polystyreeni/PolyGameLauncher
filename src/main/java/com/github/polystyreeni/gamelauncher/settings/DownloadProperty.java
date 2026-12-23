package com.github.polystyreeni.gamelauncher.settings;

import java.util.Objects;

import com.github.polystyreeni.gamelauncher.data.DownloadType;

/**
 * POJO for download property.
 */
public class DownloadProperty {
    private final String versionUrl;
    private final String downloadUrl;
    private final String changeLogUrl;
    private final DownloadType type;

    private DownloadProperty(Builder builder) {
        this.versionUrl = builder.versionUrl;
        this.downloadUrl = builder.downloadUrl;
        this.changeLogUrl = builder.changeLogUrl;
        this.type = builder.type;
    }

    public String getVersionUrl() {
        return this.versionUrl;
    }

    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    public String getChangeLogUrl() {
        return this.changeLogUrl;
    }

    public DownloadType getType() {
        return this.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.versionUrl, this.downloadUrl, this.changeLogUrl, this.type);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        final DownloadProperty other = (DownloadProperty) obj;
        return Objects.equals(this.versionUrl, other.versionUrl) 
            && Objects.equals(this.downloadUrl, other.downloadUrl)
            && Objects.equals(this.changeLogUrl, other.changeLogUrl)
            && this.type == other.type;
    }

    @Override
    public String toString() {
        return "DownloadProperty [versionUrl=" + this.versionUrl 
            + ", downloadUrl=" + this.downloadUrl 
            + ", changeLogUrl=" + this.changeLogUrl 
            + ", type=" + this.type + "]";
    }

    public static class Builder {
        private String versionUrl;
        private String downloadUrl;
        private String changeLogUrl;
        private DownloadType type;

        public Builder withVersionUrl(String versionUrl) {
            this.versionUrl = versionUrl;
            return this;
        }

        public Builder withDownloadUrl(String downloadUrl) {
            this.downloadUrl = downloadUrl;
            return this;
        }

        public Builder withChangeLogUrl(String changeLogUrl) {
            this.changeLogUrl = changeLogUrl;
            return this;
        }

        public Builder withDownloadType(String typeStr) {
            this.type = DownloadType.valueOf(typeStr);
            return this;
        }

        public DownloadProperty build() {
            return new DownloadProperty(this);
        }
    }
}