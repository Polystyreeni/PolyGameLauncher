package com.github.polystyreeni.gamelauncher.web;

import java.nio.file.Path;

import com.github.polystyreeni.gamelauncher.core.Destroyable;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;

/**
 * Interface for download task.
 */
public interface DownloadProcessor extends Destroyable {
    /**
     * Processes downloaded file. 
     * @param downloadedFile compressed downloaded file.
     * @return path where the game version was created.
     * @throws DownloadProcessorException if processing fails
     */
    Path processDownload(Path downloadedFile) throws DownloadProcessorException;
}