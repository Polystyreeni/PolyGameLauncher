package com.github.polystyreeni.gamelauncher.settings;

import java.util.ArrayList;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.github.polystyreeni.gamelauncher.log.Logger;

/**
 * Parses launcher properties from XML.
 * 
 * NOTE: Not thread safe!
 */
public class LauncherPropertiesHandler extends DefaultHandler {
    private static final String NAME_ROOT = "properties";
    private static final String NAME_LINKS = "remoteLinks";
    private static final String NAME_LINK = "remoteLink";
    private static final String NAME_LINK_TYPE = "type";
    private static final String NAME_VERSION_LINK = "versionUrl";
    private static final String NAME_CHANGELOG_LINK = "changeLogUrl";
    private static final String NAME_DOWNLOAD_LINK = "downloadUrl";
    private static final String NAME_LAUNCH_PATH = "launchPath";
    private static final String NAME_SAVE_PATH = "savePath";
    private static final String NAME_CONFIG_PATH = "configPath";
    private static final String NAME_LOG_LEVEL = "logLevel";

    private LauncherProperties.Builder builder;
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
        this.builder = new LauncherProperties.Builder();
    }

    @Override
    public void startElement(String uri, String lName, String qName, Attributes attr) throws SAXException {
        switch (qName) {
            case NAME_ROOT:
                // Skip root
                break;
            case NAME_LINKS:
                this.builder.setRemoteLinks(new ArrayList<>());
                break;
            case NAME_LINK:
                this.builder.withRemoteLink(new DownloadProperty.Builder());
                break;
            case NAME_LINK_TYPE, NAME_VERSION_LINK, 
                NAME_CHANGELOG_LINK, NAME_DOWNLOAD_LINK, 
                NAME_LAUNCH_PATH, NAME_SAVE_PATH, 
                NAME_CONFIG_PATH, NAME_LOG_LEVEL:
                this.elementValue = new StringBuilder();
                break;
            default:
                throw new IllegalArgumentException("Unsupported element " + qName);
        }
    }

    @Override
    public void endElement(String url, String localName, String qName) throws SAXException {
        switch (qName) {
            case NAME_VERSION_LINK:
                latestProperty().withVersionUrl(elementValue.toString());
                break;
            case NAME_DOWNLOAD_LINK:
                latestProperty().withDownloadUrl(elementValue.toString());
                break;
            case NAME_CHANGELOG_LINK:
                latestProperty().withChangeLogUrl(elementValue.toString());
                break;
            case NAME_LINK_TYPE:
                latestProperty().withDownloadType(elementValue.toString());
                break;
            case NAME_LAUNCH_PATH:
                builder.withLaunchPath(elementValue.toString());
                break;
            case NAME_SAVE_PATH:
                builder.withSavePath(elementValue.toString());
                break;
            case NAME_CONFIG_PATH:
                builder.withConfigPath(elementValue.toString());
                break;
            case NAME_LOG_LEVEL:
                builder.withLogLevel(Logger.LogLevel.valueOf(elementValue.toString()));
                break;
            default:
                break;
        }
    }

    /**
     * Gets the parsed launcher properties.
     * @return
     */
    public LauncherProperties getLauncherProperties() {
        return this.builder.build();
    }

    private DownloadProperty.Builder latestProperty() {
        return this.builder.getRemoteLinks().getLast();
    }
}
