package com.github.polystyreeni.gamelauncher.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Consumer;

import com.github.polystyreeni.gamelauncher.core.SettingsManager;
import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Test implementation of WebClient that uses files from the file system
 */
public class FileBasedTestWebClient implements WebClient {

    private static final GameVersion GAME_VERSION = new GameVersion(0, 2, 1, true, 0);
    private static final Path CHANGELOG_PATH = Paths.get("launchertest", "changelog.txt");
    private static final Path GAME_PATH = Paths.get("launchertest", "Build.zip");

    private final SettingsManager settingsManager;

    public FileBasedTestWebClient(SettingsManager settingsManager) {
        this.settingsManager = settingsManager;
    }

    @Override
    public GameVersion fetchVersion() throws WebClientException {
        return GAME_VERSION;
    }

    @Override
    public Path downloadGame(Consumer<LauncherStatus> downloadStatusConsumer)
            throws WebClientException, DownloadProcessorException {
        downloadStatusConsumer.accept(LauncherStatus.DOWNLOADING);

        final LauncherSettings settings = this.settingsManager.getSettings();
        try {
            System.out.println("downloadGame started");
            Thread.sleep(5000L);
            // Do not call destroy here, otherwise the test file will be removed
            return new DefaultZipDownloadProcessor(settings, GAME_VERSION, downloadStatusConsumer)
                .processDownload(GAME_PATH);
        } catch (InterruptedException e) {
            // NOP
            return null;
        }
    }

    @Override
    public String fetchChangeLog() throws WebClientException {
        try {
            return Files.readString(CHANGELOG_PATH);
        } catch (IOException e) {
            throw new WebClientException(e);
        }
    }
}