package com.github.polystyreeni.gamelauncher.core;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.data.VersionRepository;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;
import com.github.polystyreeni.gamelauncher.install.PostInstallTaskQueue;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;
import com.github.polystyreeni.gamelauncher.settings.VersionInstall;
import com.github.polystyreeni.gamelauncher.web.WebClient;
import com.github.polystyreeni.gamelauncher.web.WebClient.WebClientException;

/**
 * Handles file downloading and installing.
 */
public class DownloadHandler implements Destroyable {

    private final ExecutorService executorService;
    private final WebClient webClient;
    private final VersionRepository versionRepository;
    private final SettingsManager settingsManager;
    private final LauncherProperties launcherProperties;

    private final List<DownloadHandlerListener> listeners = new CopyOnWriteArrayList<>();

    private volatile boolean running = false;
    private volatile GameVersion fetchedVersion = null;
    private volatile LauncherStatus status = LauncherStatus.INITIALIZING;

    public DownloadHandler(ExecutorService executorService, WebClient webClient, 
        VersionRepository versionRepository, SettingsManager settingsManager,
        LauncherProperties launcherProperties) {
        this.executorService = executorService;
        this.webClient = webClient;
        this.versionRepository = versionRepository;
        this.settingsManager = settingsManager;
        this.launcherProperties = launcherProperties;
    }

    @Override
    public void destroy() {
        this.executorService.shutdown();
    }

    /**
     * Checks if a download/decompressing process in in progress.
     * @return true if a process is running.
     */
    public boolean isRunning() {
        return this.running;
    }

    /**
     * Return the latest fetched version.
     * @return the latest fetched version. Can be null.
     */
    public GameVersion getFetchedVersion() {
        return this.fetchedVersion;
    }

    /**
     * Checks for game updates from remote service.
     */
    public void checkForUpdates() {
        if (this.running) {
            Logger.getInstance().debug("Already running");
            return;
        }

        this.executorService.submit(this::checkForUpdatesInternal);
    }

    /**
     * Requests a change log from remote.
     * @param resultConsumer consumer for result.
     */
    public void requestChangeLog(final Consumer<String> resultConsumer) {
        this.executorService.submit(() -> {
            try {
                final String changeLog = this.webClient.fetchChangeLog();
                resultConsumer.accept(changeLog);
            } catch (Exception e) {
                Logger.getInstance().warn("Failed to fetch changelog data", e);
                resultConsumer.accept(null);
            }
        });
    }

    /**
     * Confirms a pending version update. Should only be called when waiting for version update.
     */
    public void confirmUpdate() {
        if (LauncherStatus.REQUESTING_VERSION_UPDATE != this.status) {
            throw new IllegalStateException("Cannot confirm update when update is not pending (status=" + this.status+ ")");
        }

        this.executorService.submit(() -> updateInternal(false));
    }

    /**
     * Rejects a pending version update. Should only be called when waiting for version update.
     */
    public void rejectVersionUpdate() {
        if (LauncherStatus.REQUESTING_VERSION_UPDATE != this.status) {
            throw new IllegalStateException("Cannot reject version update when update is not pending (status=" + this.status+ ")");
        }

        setStatus(LauncherStatus.READY_OFFLINE);
        this.running = false;
    }

    /**
     * Adds a listener that gets notified when state changes.
     * @param listener listener to add.
     */
    public void addListener(DownloadHandlerListener listener) {
        this.listeners.add(listener);
        listener.onStatusChange(status);
    }

    /**
     * Removes a listener.
     * @param listener listener to remove.
     */
    public void removeListener(DownloadHandlerListener listener) {
        this.listeners.remove(listener);
    }

    private void checkForUpdatesInternal() {
        try {
            final GameVersion latestRemote = this.webClient.fetchVersion();
            final GameVersion latestInstalled = this.versionRepository.getLatestVersion();

            Logger.getInstance().debug("Latest version is {0}", latestInstalled);

            this.fetchedVersion = latestRemote;

            if (latestInstalled == null) {
                Logger.getInstance().debug("No previous version installed, installing");
                this.status = LauncherStatus.REQUESTING_VERSION_UPDATE;
                confirmUpdate();
            } else if (latestRemote.isNewer(latestInstalled)) {
                if (latestRemote.isPatchOfSameVersion(latestInstalled)) {
                    // Patches are installed without user confirmation as they *should* not contain
                    // breaking changes.
                    applyPatch();
                } else {
                    setStatus(LauncherStatus.REQUESTING_VERSION_UPDATE);
                }
            } else {
                setStatus(LauncherStatus.READY);
            }
        } catch (WebClientException e) {
            Logger.getInstance().warn("Version fetch failed: {0}", e.getMessage(), e);
            setStatus(LauncherStatus.READY_OFFLINE);
        }
    }

    private void updateInternal(boolean patch) {
        setStatus(patch ? LauncherStatus.PATCHING : LauncherStatus.DOWNLOADING);
        this.running = true;
        try {
            final Path installPath = this.webClient.downloadGame(this::setStatus);
            final String absolutePathStr = installPath.toAbsolutePath().toString();
            this.settingsManager.setSettings(new LauncherSettings.Builder(this.settingsManager.getSettings())
                .withActiveVersion(this.fetchedVersion)
                .addVersionInstall(new VersionInstall.Builder(this.fetchedVersion, absolutePathStr))
                .build());
            this.versionRepository.add(this.fetchedVersion, absolutePathStr);

            if (patch) {
                // Patch has no post tasks but it should remove all non-patched versions
                Logger.getInstance().debug("Patch, removing old versions ");
                final List<GameVersion> versionsRemoved = this.versionRepository
                    .removeOldPatchesOf(this.fetchedVersion);
                this.settingsManager.setSettings(new LauncherSettings.Builder(this.settingsManager.getSettings())
                    .withVersionsRemoved(versionsRemoved).build());
            } else {
                // Run post tasks
                final PostInstallTaskQueue taskQueue = new PostInstallTaskQueue(fetchedVersion, 
                    this.settingsManager.getSettings(), this.versionRepository, this.launcherProperties);
                taskQueue.process();
            }

            setStatus(LauncherStatus.READY);
        } catch (WebClientException e) {
            Logger.getInstance().warn("Failed to download latest game version", e);
            setStatus(LauncherStatus.READY_OFFLINE);
        } catch (DownloadProcessorException e) {
            Logger.getInstance().warn("Failed to unpack downloaded version", e);
            setStatus(LauncherStatus.READY_OFFLINE);
        } finally {
            this.running = false;
        }
    }

    private void applyPatch() {
        Logger.getInstance().debug("Applying patch");
        updateInternal(true);
    }

    private void setStatus(LauncherStatus status) {
        this.status = status;
        this.listeners.forEach(l -> l.onStatusChange(this.status));
    }
}
