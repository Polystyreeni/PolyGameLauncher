package com.github.polystyreeni.gamelauncher.install;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

import com.github.polystyreeni.gamelauncher.exception.PostInstallTaskException;
import com.github.polystyreeni.gamelauncher.log.Logger;

public class ClearSavesTask implements PostInstallTask {

    private final Path installPath;
    private final String savePathStr;
    private final String configPathStr;

    public ClearSavesTask(String installPathStr, String savePathStr, String configPathStr) {
        this.installPath = Paths.get(installPathStr);
        this.savePathStr = savePathStr;
        this.configPathStr = configPathStr;
    }

    @Override
    public void execute() throws PostInstallTaskException {
        try {
            final String installPathStr = installPath.toAbsolutePath().toString();
            final Path savePath = Path.of(installPathStr, this.savePathStr);
            final Path configPath = Path.of(installPathStr, this.configPathStr);

            clearDirectory(savePath);
            clearDirectory(configPath);            
        } catch (Exception e) {
            throw new PostInstallTaskException(e);
        }
    }

    private static void clearDirectory(Path path) throws IOException {
        Logger.getInstance().debug("Deleting files from {0}", path.toAbsolutePath().toString());
        try (Stream<Path> paths = Files.walk(path)) {
            paths.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }
}