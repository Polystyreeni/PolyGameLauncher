package com.github.polystyreeni.gamelauncher.web;

import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpClient.Version;
import java.time.Duration;

public class HttpClientFactory {
    private HttpClientFactory() {
        // Static class
    }

    public static HttpClient create() {
        return HttpClient.newBuilder()
            .version(Version.HTTP_2)
            .followRedirects(Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(20))
            .build();
    }
}