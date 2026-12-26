package com.github.polystyreeni.gamelauncher.core;

import java.io.File;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettingsHandler;
import com.github.polystyreeni.gamelauncher.settings.SettingsWriter;

/**
 * Handles saving and loading of settings.
 */
public class SettingsManager {

    // Immutable, so volatile should be fine
    private volatile LauncherSettings settings = null;

    public SettingsManager() {
        // NOP
    }

    /**
     * Gets the active launcher settings.
     * @return active settings.
     */
    public LauncherSettings getSettings() {
        return this.settings;
    }

    /**
     * Sets the active launcher settings.
     * @param settings settings to set
     */
    public void setSettings(LauncherSettings settings) {
        this.settings = settings;
    }

    /**
     * Loads settings from the default settings file.
     * @return parsed settings. Null if file is not found or is malformed.
     */
    public LauncherSettings loadSettings() {
        final File settingsFiles = Constants.SETTINGS_PATH.toAbsolutePath().toFile();
        if (!settingsFiles.exists()) {
            Logger.getInstance().info("Settings file does not exist");
            return null;
        }

        try {
            final SAXParserFactory factory = SAXParserFactory.newInstance();
            final SAXParser parser = factory.newSAXParser();
            final LauncherSettingsHandler handler = new LauncherSettingsHandler();
            parser.parse(settingsFiles, handler);
            return handler.getLauncherSettings();
        } catch (Exception e) {
            Logger.getInstance().warn("Failed to parse launcher settings", e);
            return null;
        }
    }

    /**
     * Saves the given settings to a file.
     * @param settings settings to save.
     */
    public void saveSettings(LauncherSettings settings) {
        Logger.getInstance().debug("Saving settings");
        try {
            final SettingsWriter writer = new SettingsWriter(settings);
            writer.write();
        } catch (Exception e) {
            Logger.getInstance().warn("Failed to write settings", e);
        }
    }
}