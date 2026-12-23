package com.github.polystyreeni.gamelauncher.web;

import java.nio.file.Path;

import com.github.polystyreeni.gamelauncher.web.WebClient.WebClientException;

/**
 * Interface for downloading file.
 */
public interface FileDownloader {
    /**
     * Downloads file from the given URL.
     * @param downloadUrl url to download file from.
     * @return path where the file was downloaded.
     */
    Path downloadFile(String downloadUrl) throws WebClientException;
}