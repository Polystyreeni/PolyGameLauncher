package com.github.polystyreeni.gamelauncher.install;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.VersionRepository;
import com.github.polystyreeni.gamelauncher.exception.PostInstallTaskException;
import com.github.polystyreeni.gamelauncher.log.Logger;

/**
 * Trasnfer saves and user files from old version to new version.
 */
public class SaveTransferTask implements PostInstallTask {
    private final String savePathStr;
    private final String configPathStr;
    private final GameVersion installedVersion;
    private final VersionRepository versionRepository;

    public SaveTransferTask(String savePathStr, String configPathStr, 
            GameVersion installedVersion, VersionRepository versionRepository) {
        this.savePathStr = savePathStr;
        this.configPathStr = configPathStr;
        this.installedVersion = installedVersion;
        this.versionRepository = versionRepository;
    }

    @Override
    public void execute() throws PostInstallTaskException {
        try {
            final String installPath = this.versionRepository.getInstallPath(this.installedVersion);
            final List<GameVersion> sorted = this.versionRepository.findSorted();

            if (sorted.size() > 1) {
                final GameVersion previous = sorted.get(sorted.size() - 2);
                Logger.getInstance().debug("Version to transfer files from: {0}", previous);

                final String oldPathStr = this.versionRepository.getInstallPath(previous);

                transferDirectory(oldPathStr, installPath, this.savePathStr);
                transferDirectory(oldPathStr, installPath, this.configPathStr);
            }
        } catch (Exception e) {
            throw new PostInstallTaskException(e);
        }
    }

    private void transferDirectory(String oldPath, String newPath, String toTranferPath) throws IOException {
        final Path sourcePath = Path.of(oldPath, toTranferPath);
        final int sourcePathLength = sourcePath.toAbsolutePath().toString().length();
        final String targetPathStr = Path.of(newPath, toTranferPath).toAbsolutePath().toString();
        
        Files.walk(sourcePath).forEach(source -> {
            final Path destination = Paths.get(targetPathStr, 
                source.toAbsolutePath().toString().substring(sourcePathLength));
            try {
                Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                Logger.getInstance().warn("Failed to copy old file {0}", e.getMessage(), e);
            }
        });
    }
}