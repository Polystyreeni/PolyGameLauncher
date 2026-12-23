package com.github.polystyreeni.gamelauncher.core;

import com.github.polystyreeni.gamelauncher.data.LauncherStatus;

/**
 * Listens events from DownloadHandler.
 */
public interface DownloadHandlerListener {
    void onStatusChange(LauncherStatus newStatus);
}
