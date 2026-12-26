package com.github.polystyreeni.gamelauncher.core;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import com.github.polystyreeni.gamelauncher.exception.InitializationException;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;
import com.github.polystyreeni.gamelauncher.settings.LauncherPropertiesHandler;

/**
 * Loads launcher properties.
 */
public class PropertiesInitialier {

    private PropertiesInitialier() {
        // Static class
    }

    /**
     * Initializes launcher properties from config file.
     * @return parsed properties.
     * @throws InitializationException if initializing properties fails.
     */
    public static LauncherProperties initialize() throws InitializationException {
        try {
            final SAXParserFactory factory = SAXParserFactory.newInstance();
            final SAXParser saxParser = factory.newSAXParser();
            final LauncherPropertiesHandler handler = new LauncherPropertiesHandler();

            saxParser.parse(Constants.PROPERTIES_PATH.toFile(), handler);
            return handler.getLauncherProperties();
        } catch (Exception e) {
            throw new InitializationException(e);
        }
    }
}