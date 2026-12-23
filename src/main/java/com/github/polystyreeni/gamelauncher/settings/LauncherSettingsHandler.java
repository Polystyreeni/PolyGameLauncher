package com.github.polystyreeni.gamelauncher.settings;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.github.polystyreeni.gamelauncher.data.GameVersion;

/**
 * Parses launcher settings.
 * 
 * NOTE: Not thread safe!
 */
public class LauncherSettingsHandler extends DefaultHandler {

    private LauncherSettings.Builder builder;
    private StringBuilder elementValue;

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        if (this.elementValue == null) {
            this.elementValue = new StringBuilder();
        } else {
            this.elementValue.append(ch, start, length);
        }
    }

    @Override
    public void startDocument() throws SAXException {
        this.builder = new LauncherSettings.Builder();
    }

    @Override
    public void startElement(String uri, String lName, String qName, Attributes attr) throws SAXException {
        switch (qName) {
            case SettingsConstants.NAME_ROOT:
                // NOP
                break;
            case SettingsConstants.NAME_DOWNLOAD_PATH, SettingsConstants.NAME_SEPARATE_DOWNLOADS, 
                SettingsConstants.NAME_CLEAR_ON_OVERWRITE, SettingsConstants.NAME_TRANSFER_SAVES, 
                SettingsConstants.NAME_VERSION_INSTALL_PATH, SettingsConstants.NAME_VERSION_INSTALL_VERSION,
                SettingsConstants.NAME_ACTIVE_VERSION:
                this.elementValue = new StringBuilder();
                break;
            case SettingsConstants.NAME_VERSION_INSTALL:
                this.builder.addVersionInstall(new VersionInstall.Builder());
                break;
            case SettingsConstants.NAME_VERSION_INSTALLS:
                // NOP, version installs list initialized in builder
                break;
            default:
                throw new IllegalArgumentException("Unsupported element " + qName);
        }
    }

    @Override
    public void endElement(String url, String localName, String qName) throws SAXException {
        try {
            switch (qName) {
                case SettingsConstants.NAME_DOWNLOAD_PATH:
                    this.builder.withDownloadPath(this.elementValue.toString());
                    break;
                case SettingsConstants.NAME_SEPARATE_DOWNLOADS:
                    this.builder.withSeparateDownloads(Boolean.parseBoolean(this.elementValue.toString()));
                    break;
                case SettingsConstants.NAME_TRANSFER_SAVES:
                    this.builder.withTransferSavesFromOld(Boolean.parseBoolean(this.elementValue.toString()));
                    break;
                case SettingsConstants.NAME_CLEAR_ON_OVERWRITE:
                    this.builder.withClearSavesOnVersionOverwrite(Boolean.parseBoolean(this.elementValue.toString()));
                    break;
                case SettingsConstants.NAME_VERSION_INSTALL_VERSION:
                    latestVersion().withVersion(GameVersion.parse(this.elementValue.toString()));
                    break;
                case SettingsConstants.NAME_VERSION_INSTALL_PATH:
                    latestVersion().withInstallPath(this.elementValue.toString());
                    break;
                case SettingsConstants.NAME_ACTIVE_VERSION:
                    System.out.println("Trying to parse version: " + this.elementValue.toString());
                    GameVersion version = GameVersion.parse(this.elementValue.toString());
                    if (GameVersion.UNINITIALIZED_VERSION.equals(version)) {
                        version = null;
                    }
                    this.builder.withActiveVersion(version);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            throw new SAXException(e);
        }
    }

    public LauncherSettings getLauncherSettings() {
        return this.builder.build();
    }

    private VersionInstall.Builder latestVersion() {
        return this.builder.getVersionInstalls().getLast();
    }
}
