package com.github.polystyreeni.gamelauncher.web;

import java.nio.file.Path;
import java.util.function.Consumer;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;

/**
 * Handles communication with remote data source.
 */
public interface WebClient {

    /**
     * Fetches the game version.
     * @return game version fetched.
     */
    GameVersion fetchVersion() throws WebClientException;

    /**
     * Downloads the game from web.
     * @param downloadStatusConsumer status consumer
     * @return Path where the game was downloaded.
     */
    Path downloadGame(Consumer<LauncherStatus> downloadStatusConsumer) throws WebClientException, DownloadProcessorException;

    /**
     * Fetches the change log of the game.
     * @return changelog as string.
     */
    String fetchChangeLog() throws WebClientException;

    public static class WebClientException extends Exception {
        public WebClientException() {
            super();
        }

        public WebClientException(String msg) {
            super(msg);
        }

        public WebClientException(Throwable t) {
            super(t);
        }
    }
}