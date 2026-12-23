package com.github.polystyreeni.gamelauncher.web;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.function.Consumer;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.core.SettingsManager;
import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;
import com.github.polystyreeni.gamelauncher.exception.InvalidVersionException;
import com.github.polystyreeni.gamelauncher.settings.DownloadProperty;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Synchronous HTTP web client.
 */
public class DefaultWebClient implements WebClient {

    private final LauncherProperties launcherProperties;
    private final SettingsManager settingsManager;
    private final DownloadProcessorFactory downloadProcessorFactory;

    private final HttpClient httpClient;

    // TODO: If the app is running for a long time, it could be benefitial to 
    // invalidate these after a timeout
    private DownloadProperty latestProperty = null;
    private GameVersion lastFetchedVersion = null;
    private String cachedChangeLog = null;

    public DefaultWebClient(LauncherProperties launcherProperties, SettingsManager settingsManager) {
        this.httpClient = HttpClientFactory.create();
        this.launcherProperties = launcherProperties;
        this.settingsManager = settingsManager;
        this.downloadProcessorFactory = new DownloadProcessorFactory();
    }

    @Override
    public GameVersion fetchVersion() throws WebClientException {
        if (this.latestProperty == null) {
            this.latestProperty = findLatestProperty();
        }

        if (this.lastFetchedVersion != null) {
            return lastFetchedVersion;
        }

        if (this.latestProperty != null) {
            return fetchVersionInfo(this.latestProperty);
        }

        throw new WebClientException("No valid remote configurations found");
    }

    @Override
    public Path downloadGame(Consumer<LauncherStatus> downloadStatusConsumer) 
            throws WebClientException, DownloadProcessorException {
        if (this.latestProperty == null) {
            this.latestProperty = findLatestProperty();
        }

        if (this.latestProperty == null) {
            throw new WebClientException("No valid remote configuration found");
        }

        final LauncherSettings settings = this.settingsManager.getSettings();
        if (settings == null || !Files.exists(Path.of(settings.getDownloadPath()))) {
            throw new WebClientException("Invalid settings");
        }

        final HttpFileDownloader downloader = new HttpFileDownloader(httpClient, Constants.DOWNLOADED_ZIP_PATH);
        final Path fileDownloaded = downloader.downloadFile(this.latestProperty.getDownloadUrl());

        final DownloadProcessor processor = this.downloadProcessorFactory
            .createProcessor(this.latestProperty, settings, this.lastFetchedVersion, downloadStatusConsumer);

        final Path fileInstalled = processor.processDownload(fileDownloaded);

        // Cleanup
        processor.destroy();

        return fileInstalled;
    }

    @Override
    public String fetchChangeLog() throws WebClientException {
        if (this.cachedChangeLog != null) {
            // Already fetched once, no need to fetch again.
            return this.cachedChangeLog;
        }

        if (this.latestProperty == null) {
            this.latestProperty = findLatestProperty();
        }

        final HttpResponse<String> response = httpStringResponse(this.latestProperty.getChangeLogUrl());
        if (response.statusCode() == 200) {
            this.cachedChangeLog = response.body();
            return this.cachedChangeLog;
        } else {
            throw new WebClientException("Server responded with status code " + response.statusCode());
        }
    }

    private DownloadProperty findLatestProperty() throws WebClientException {
        // Search through all links, find the most recent one
        GameVersion latestVersion = null;
        WebClientException latestException = null;
        DownloadProperty newestProperty = null;
        for (DownloadProperty property : launcherProperties.getRemoteLinks()) {
            System.out.println("Checking for property: " + property);
            try {
                GameVersion version = fetchVersionInfo(property);
                if (version.isNewer(latestVersion)) {
                    System.out.println("Latest version is " + version);
                    latestVersion = version;
                    newestProperty = property;
                }
            } catch (WebClientException e) {
                latestException = e;
            }
        }

        if (latestVersion == null) {
            if (latestException != null) {
                throw latestException;
            }
            throw new WebClientException("No version info could be downloaded");
        }

        this.lastFetchedVersion = latestVersion;
        return newestProperty;
    }

    private GameVersion fetchVersionInfo(DownloadProperty property) throws WebClientException {
        System.out.println("Fetching version from " + property.getVersionUrl());
        final HttpResponse<String> response = httpStringResponse(property.getVersionUrl());
        System.out.println("Respnse = " + response.body());
        if (response.statusCode() == 200) {
            try {
                return GameVersion.parse(response.body());
            } catch (InvalidVersionException e) {
                throw new WebClientException(e);
            }
        } else {
            throw new WebClientException("Server responded with status code " + response.statusCode());
        }
    }

    private HttpResponse<String> httpStringResponse(String url) throws WebClientException {
        final HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(10L))
            .GET()
            .build();

        try {
            return this.httpClient.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new WebClientException(e);
        }
    }
}