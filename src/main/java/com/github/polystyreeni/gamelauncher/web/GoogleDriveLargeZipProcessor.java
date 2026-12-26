package com.github.polystyreeni.gamelauncher.web;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.DownloadProperty;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;
import com.github.polystyreeni.gamelauncher.web.WebClient.WebClientException;

/**
 * Handles processing of Google drive large zip files. Google Drive may require additional
 * processing to bypass virus scan screens presented to the downloader. The processor will 
 * update the download link and re-download the file if necessary.
 */
public class GoogleDriveLargeZipProcessor extends DefaultZipDownloadProcessor {
    private static final String HTML_PREFIX = "<!DOCTYPE html>";
    private static final String DOWNLOAD_LINK_TEMPLATE = "https://drive.usercontent.google.com/download?id={0}&export=download&confirm=t&uuid={1}";
    private final DownloadProperty downloadProperty;
    private final Supplier<FileDownloader> fileDownloaderSupplier;

    public GoogleDriveLargeZipProcessor(LauncherSettings settings, GameVersion version, 
        Consumer<LauncherStatus> statusConsumer,
        DownloadProperty downloadProperty,
        Supplier<FileDownloader> fileDownloaderSupplier) {
        super(settings, version, statusConsumer);
    
        this.downloadProperty = downloadProperty;
        this.fileDownloaderSupplier = fileDownloaderSupplier;
    }

    @Override
    public Path processDownload(Path downloadedFile) throws DownloadProcessorException {
        if (isHtmlFile(downloadedFile)) {
            // Bypass Google Drive virus check screen
            final String fileId = extractFileId(this.downloadProperty.getDownloadUrl());
            final String uuid = getConfirmationToken(downloadedFile);
            final String newUrl = DOWNLOAD_LINK_TEMPLATE.replace("{0}", fileId).replace("{1}", uuid);
            Logger.getInstance().trace("New url = {0}", newUrl);
            return reDownloadFile(newUrl);
        }

        // Handle unzipping normally
        return super.processDownload(downloadedFile);
    }

    private Path reDownloadFile(String newUrl) throws DownloadProcessorException {
        try {
            final Path downloadedFile = this.fileDownloaderSupplier.get().downloadFile(newUrl);
            return super.processDownload(downloadedFile);
        } catch (WebClientException e) {
            throw new DownloadProcessorException(e);
        }
    }

    private static boolean isHtmlFile(Path downloadedFile) throws DownloadProcessorException {
        final File file = downloadedFile.toFile();
        if (!file.isFile()) {
            throw new IllegalArgumentException("Download path does not point to a file");
        }

        // If the length is less than 50kB, we assume the file downloaded is the HTML page
        // asking the user for download confirmation
        if (file.length() / 1024 < 50) {
            // Double-check and see if the page is HTML
            try {
                final String data = Files.readString(downloadedFile);
                return data.startsWith(HTML_PREFIX);
            } catch (Exception e) {
                throw new DownloadProcessorException("Cannot check downloaded file contents");
            }
        }

        return false;
    }

    private static String extractFileId(String downloadUrl) {
        final String idPrefix = "id=";
        final int startIndex = downloadUrl.indexOf(idPrefix) + idPrefix.length();
        final int nextParamPos = downloadUrl.substring(startIndex).indexOf("&");

        return nextParamPos > 0 
            ? downloadUrl.substring(startIndex, nextParamPos)
            : downloadUrl.substring(startIndex);
    }

    private static String getConfirmationToken(Path htmlFile) throws DownloadProcessorException {
        try {
            final String htmlData = Files.readString(htmlFile);
            // Confirmation token is within a hidden input element with the name "uuid" and 
            // value of the UUID we want
            final String fromUuidToEnd = htmlData.substring(htmlData.indexOf("name=\"uuid\""));

            // First value element contains the UUID
            final String valuePrefix = "value=";
            final int startOfUuid = fromUuidToEnd.indexOf(valuePrefix) + valuePrefix.length();

            // UUID Ends with >
            final int endOfUuid = fromUuidToEnd.indexOf(">");

            return fromUuidToEnd.substring(startOfUuid, endOfUuid).replace("\"", "");
        } catch (Exception e) {
            throw new DownloadProcessorException("Could not get user token from file: " + e.getMessage());
        }
    }
}