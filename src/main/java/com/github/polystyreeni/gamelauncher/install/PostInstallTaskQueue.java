package com.github.polystyreeni.gamelauncher.install;

import java.util.ArrayList;
import java.util.List;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.VersionRepository;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Queue of tasks to peform once the game is installed.
 */
public class PostInstallTaskQueue {

    private final List<PostInstallTask> tasks;

    public PostInstallTaskQueue(GameVersion installedVersion, LauncherSettings settings,
            VersionRepository versionRepository, LauncherProperties launcherProperties) {
        this.tasks = createTasks(installedVersion, settings, versionRepository, launcherProperties);
    }

    public void process() {
        for (PostInstallTask task : this.tasks) {
            try {
                task.execute();
            } catch (Exception e) {
                Logger.getInstance().warn("Failed to execute {0}", task.getClass().getSimpleName(), e);
            }
        }
    }

    private List<PostInstallTask> createTasks(GameVersion installedVersion, LauncherSettings settings, 
            VersionRepository versionRepository, LauncherProperties launcherProperties) {
        final List<PostInstallTask> tasks = new ArrayList<>();

        if (settings.isTransferSavesFromOld()) {
            tasks.add(new SaveTransferTask(launcherProperties.getSavePath(),
                launcherProperties.getConfigPath(), installedVersion, versionRepository));
        }

        if (settings.clearSavesOnVersionOverride()) {
            tasks.add(new ClearSavesTask(versionRepository.getInstallPath(installedVersion),
                launcherProperties.getSavePath(), launcherProperties.getConfigPath()));
        }

        return tasks;
    }
}