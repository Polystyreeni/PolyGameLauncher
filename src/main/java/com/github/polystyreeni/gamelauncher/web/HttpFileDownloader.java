package com.github.polystyreeni.gamelauncher.web;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Path;

import com.github.polystyreeni.gamelauncher.web.WebClient.WebClientException;

/**
 * Downloads data to file over HTTP.
 */
public class HttpFileDownloader implements FileDownloader {

    private final HttpClient httpClient;
    private final Path fileDownloadPath;

    public HttpFileDownloader(HttpClient httpClient, Path fileDownloadPath) {
        this.httpClient = httpClient;
        this.fileDownloadPath = fileDownloadPath;
    }

    @Override
    public Path downloadFile(String downloadUrl) throws WebClientException {
        final HttpRequest request = HttpRequest.newBuilder().uri(URI.create(downloadUrl))
            .GET().build();

        try {
            final HttpResponse<Path> response = this.httpClient.send(request, BodyHandlers.ofFile(this.fileDownloadPath));
            if (response.statusCode() == 200) {
                return response.body();
            } else {
                throw new WebClientException("Server responded with status code " + response.statusCode());
            }
        } catch (Exception e) {
            throw new WebClientException(e);
        }
    }
}
