package com.github.polystyreeni.gamelauncher.core;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.github.polystyreeni.gamelauncher.exception.LaunchGameException;
import com.github.polystyreeni.gamelauncher.settings.LauncherProperties;

/**
 * Starts the game.
 * 
 * NOTE: This only works on Windows as it's assumed the game currently only supports windows. 
 * On macOS/Linux, launching the game will always fail.
 */
public class GameStarter {
    private final LauncherProperties properties;

    public GameStarter(LauncherProperties properties) {
        this.properties = properties;
    }

    public void launchGame(String installPath) throws LaunchGameException {
        System.out.println("Starting game");

        final Path launchPath = Paths.get(installPath, properties.getLaunchPath());
        System.out.println("Launch path = " + launchPath.toAbsolutePath().toString());

        final String os = System.getProperty("os.name");
        if (!os.toLowerCase().contains("windows")) {
            throw new LaunchGameException("Unsupported operating system");
        }

        launchOnWindows(launchPath);
    }

    private void launchOnWindows(Path launchPath) throws LaunchGameException {
        try {
            new ProcessBuilder(launchPath.toAbsolutePath().toString()).start();
        } catch (IOException e) {
            throw new LaunchGameException(e);
        }
    }
}