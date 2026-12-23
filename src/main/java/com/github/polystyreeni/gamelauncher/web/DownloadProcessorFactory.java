package com.github.polystyreeni.gamelauncher.web;

import java.util.function.Consumer;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.settings.DownloadProperty;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Factory for creating download processors.
 */
public class DownloadProcessorFactory {
    public DownloadProcessor createProcessor(DownloadProperty property, LauncherSettings settings, GameVersion version, 
            Consumer<LauncherStatus> statusConsumer) {
        switch (property.getType()) {
            case ZIP:
                return new DefaultZipDownloadProcessor(settings, version, statusConsumer);
            case GOOGLE_DRIVE_LARGE_ZIP:
                return new GoogleDriveLargeZipProcessor(settings, version, statusConsumer, property,
                    () -> new HttpFileDownloader(HttpClientFactory.create(), Constants.DOWNLOADED_ZIP_PATH));
            default:
                throw new IllegalArgumentException("Unsupported downloat type " + property.getType());
        }
    }
}