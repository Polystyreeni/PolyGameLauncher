package com.github.polystyreeni;

import java.util.concurrent.Executors;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.github.polystyreeni.gamelauncher.core.Destroyables;
import com.github.polystyreeni.gamelauncher.core.DownloadHandler;
import com.github.polystyreeni.gamelauncher.core.GameStarter;
import com.github.polystyreeni.gamelauncher.core.PropertiesInitialier;
import com.github.polystyreeni.gamelauncher.core.SettingsManager;
import com.github.polystyreeni.gamelauncher.data.VersionRepository;
import com.github.polystyreeni.gamelauncher.exception.InitializationException;
import com.github.polystyreeni.gamelauncher.gui.MainWindow;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;
import com.github.polystyreeni.gamelauncher.web.DefaultWebClient;
import com.github.polystyreeni.gamelauncher.web.FileBasedTestWebClient;
import com.github.polystyreeni.gamelauncher.web.WebClient;

/**
 * PolyGameLauncher
 */
public class App {
    public static void main(String[] args) {
        try {
            final Destroyables destroyables = new Destroyables();
            final LauncherProperties launcherProperties = PropertiesInitialier.initialize();

            // Initialize logger
            final Logger logger = Logger.getInstance();
            logger.setLogLevel(launcherProperties.getLogLevel());

            destroyables.add(logger);

            final SettingsManager settingsManager = new SettingsManager();
            final LauncherSettings initialSettings = settingsManager.loadSettings();
            final GameStarter gameStarter = new GameStarter(launcherProperties);
            settingsManager.setSettings(initialSettings);

            final VersionRepository versionRepository = new VersionRepository(initialSettings);

            final WebClient webClient = new DefaultWebClient(launcherProperties, settingsManager);

            // For local testing, do not use in production
            // final WebClient webClient = new FileBasedTestWebClient(settingsManager);

            final DownloadHandler downloadHandler = new DownloadHandler(Executors.newSingleThreadExecutor(), webClient,
                versionRepository, settingsManager, launcherProperties);

            destroyables.add(downloadHandler::destroy);

            // Look and feel
            try {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            } catch (Exception e) {
                logger.warn("Setting L&F failed, using default", e);
            }

            new MainWindow(versionRepository, settingsManager, initialSettings, downloadHandler, gameStarter, destroyables);
        } catch (InitializationException e) {
            System.out.println("Launcher cannot start, " + e);
        }
    }
}