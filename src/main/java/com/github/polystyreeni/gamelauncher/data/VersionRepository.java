package com.github.polystyreeni.gamelauncher.data;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CopyOnWriteArrayList;

import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Repository for all available game versions.
 */
public class VersionRepository {

    @FunctionalInterface
    public interface VersionRepoListener {
        // Would be more optimal to notify which versions change, but 
        // we're not going to have hundreds of versions anyway so this is fine for now.
        void onVersionsChanged();
    }

    private final Object lock = new Object();
    private final Map<GameVersion, String> versionMap = new HashMap<>();
    private final List<VersionRepoListener> versionRepoListeners = new CopyOnWriteArrayList<>();

    /**
     * Initializes versions from the settings file.
     * @param settings
     */
    public VersionRepository(LauncherSettings settings) {
        if (settings != null) {
            settings.getVersionInstalls().forEach(install -> {
                Logger.getInstance().debug("Adding version {0} to version repo", install.getVersion());
                add(install.getVersion(), install.getInstallPath());
            });
        }
    }

    /**
     * Finds all installed game versions in ascending order.
     * @return
     */
    public List<GameVersion> findSorted() {
        synchronized (this.lock) {
            return versionMap.entrySet().stream()
                .sorted((entry1, entry2) -> entry1.getKey().compareTo(entry2.getKey()))
                .map(Entry::getKey)
                .toList();
        }
    }

    /**
     * Gets the install path of the given version.
     * @param version version to find
     * @return install path or null if version is not installed
     */
    public String getInstallPath(GameVersion version) {
        synchronized (this.lock) {
            return this.versionMap.get(version);
        }
    }

    /**
     * Adds the game version
     * @param version version to add
     * @param path path where version is installed.
     */
    public void add(GameVersion version, String path) {
        synchronized (this.lock) {
            this.versionMap.put(version, path);
        }

        this.versionRepoListeners.forEach(VersionRepoListener::onVersionsChanged);
    }

    /**
     * Remove game version.
     * @param version version to remove
     */
    public void remove(GameVersion version) {
        final boolean removed;
        synchronized (this.lock) {
            removed = this.versionMap.remove(version) != null;
        }

        if (removed) {
            this.versionRepoListeners.forEach(VersionRepoListener::onVersionsChanged);
        }
    }

    /**
     * Gets the latest installed version.
     * @return latest installed version.
     */
    public GameVersion getLatestVersion() {
        synchronized (this.lock) {
            return this.versionMap.keySet().stream()
                .sorted(Comparator.reverseOrder())
                .findFirst()
                .orElse(null);
        }
    }

    /**
     * Removes old patches of the given version.
     * @param latestPatch version to remove patches from
     * @return removed versions
     */
    public List<GameVersion> removeOldPatchesOf(GameVersion latestPatch) {
        final List<GameVersion> toRemove;
        synchronized (this.lock) {
            toRemove = this.versionMap.keySet().stream()
                .filter(v -> latestPatch.isPatchOfSameVersion(v))
                .toList();
            Logger.getInstance().debug("Removed old patches: {0}", toRemove);
            toRemove.forEach(this.versionMap::remove);
        }

        if (!toRemove.isEmpty()) {
            this.versionRepoListeners.forEach(VersionRepoListener::onVersionsChanged);
        }

        return toRemove;
    }

    /**
     * Adds a listener that gets notified when versions change.
     * @param listener listener to add
     */
    public void addListener(VersionRepoListener listener) {
        this.versionRepoListeners.add(listener);
    }

    /**
     * Removes listener from repository.
     * @param listener listener to remove.
     */
    public void removeListener(VersionRepoListener listener) {
        this.versionRepoListeners.remove(listener);
    }
}