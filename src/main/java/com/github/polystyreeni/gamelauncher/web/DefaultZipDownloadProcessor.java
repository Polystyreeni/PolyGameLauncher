package com.github.polystyreeni.gamelauncher.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.data.GameVersion;
import com.github.polystyreeni.gamelauncher.data.LauncherStatus;
import com.github.polystyreeni.gamelauncher.exception.DownloadProcessorException;
import com.github.polystyreeni.gamelauncher.log.Logger;
import com.github.polystyreeni.gamelauncher.settings.LauncherSettings;

/**
 * Default download processor. Unzips the download file depending on user settings.
 */
public class DefaultZipDownloadProcessor implements DownloadProcessor {

    private final LauncherSettings settings;
    private final GameVersion gameVersion;
    private final Consumer<LauncherStatus> statusConsumer;

    public DefaultZipDownloadProcessor(LauncherSettings settings, GameVersion gameVersion, 
            Consumer<LauncherStatus> statusConsumer) {
        this.settings = settings;
        this.gameVersion = gameVersion;
        this.statusConsumer = statusConsumer;
    }

    @Override
    public Path processDownload(Path downloadedFile) throws DownloadProcessorException {
        final File extractPath;
        this.statusConsumer.accept(LauncherStatus.DECOMPRESSING);
        if (settings.isSeparateDownloads()) {
            // Make new directory for version
            extractPath = Path.of(settings.getDownloadPath(), Constants.INSTALL_DIR_NAME, this.gameVersion.toDirectoryString()).toFile();
            if (!extractPath.isDirectory() && !extractPath.mkdirs()) {
                throw new DownloadProcessorException("Cannot create installation directory for version " + this.gameVersion);
            }
        } else {
            // Single download file
            extractPath = Path.of(settings.getDownloadPath(), Constants.INSTALL_DIR_NAME).toFile();
            if (!extractPath.isDirectory() && !extractPath.mkdirs()) {
                throw new DownloadProcessorException("Cannot create installation directory");
            }
        }

        unzip(downloadedFile, extractPath);
        return extractPath.toPath();
    }

    @Override
    public void destroy() {
        if (Files.exists(Constants.DOWNLOADED_ZIP_PATH)) {
            try {
                Files.delete(Constants.DOWNLOADED_ZIP_PATH);
            } catch (Exception e) {
                Logger.getInstance().warn("Failed to delete temporary zip file", e);
            }
        }
    }

    protected void unzip(Path downloadedFile, File extractPath) throws DownloadProcessorException {
        final byte[] buffer = new byte[1024];

        try (final ZipInputStream zis = new ZipInputStream(new FileInputStream(downloadedFile.toFile()))) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                final File newFile = newFile(extractPath, zipEntry);
                if (zipEntry.isDirectory()) {
                    if (!newFile.isDirectory() && !newFile.mkdirs()) {
                        throw new IOException("Failed to make directory " + newFile);
                    }
                } else {
                    // Fix for Windows created archives
                    final File parent = newFile.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) {
                        throw new IOException("Failed to make directory " + parent);
                    }

                    final FileOutputStream fos = new FileOutputStream(newFile);
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }

                    fos.close();
                }

                zipEntry = zis.getNextEntry();
            }

            zis.closeEntry();
        } catch (IOException e) {
            throw new DownloadProcessorException(e);
        }
    }

    private static File newFile(File destinationDir, ZipEntry zipEntry) throws IOException {
        final File destFile = new File(destinationDir, zipEntry.getName());

        final String destDirPath = destinationDir.getCanonicalPath();
        final String destFilePath = destFile.getCanonicalPath();
        if (!destFilePath.startsWith(destDirPath + File.separator)) {
            throw new IOException("Entry is outside of the target dir " + zipEntry.getName());
        }

        return destFile;
    }
}
