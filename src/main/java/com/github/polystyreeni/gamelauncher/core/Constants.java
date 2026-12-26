package com.github.polystyreeni.gamelauncher.core;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application constants.
 */
public class Constants {
    // NOTE: If you change these, make sure to update .gitignore as well
    private static final String SETTINGS_FILE_NAME = "settings.xml";
    private static final String PROPERTIES_FILE_NAME = "config.xml";

    public static final Path SETTINGS_PATH = Path.of(SETTINGS_FILE_NAME);
    public static final Path PROPERTIES_PATH = Path.of(PROPERTIES_FILE_NAME);
    public static final Path DOWNLOADED_ZIP_PATH = Paths.get("build.zip");

    /** Directory name used when single download option is used. */
    public static final String INSTALL_DIR_NAME = "Installs";   // NOTE: If you change this, also update .gitignore

    // Version info (for About menu)
    public static final String APPLICATION_NAME = "PolyGameLauncher";
    public static final String APPLICATION_VERSION = "0.9.0";
    public static final String VERSION_CONTROL_URL = "https://github.com/Polystyreeni/PolyGameLauncher";

    // Logging
    public static final Path LOG_DIRECTORY = Path.of("log");
    public static final Path LOG_FILE_PATH = Paths.get(LOG_DIRECTORY.toString(), "log.log");
    public static final Path LOG_FILE_PREV_PATH = Paths.get(LOG_DIRECTORY.toString(), "log-prev.log");

    // Icon
    public static final String APP_ICON_NAME = "src/main/resources/app-icon.png";

    private Constants() {
        // Static utility class
    }
}