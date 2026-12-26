package com.github.polystyreeni.gamelauncher.install;

import com.github.polystyreeni.gamelauncher.exception.PostInstallTaskException;

@FunctionalInterface
public interface PostInstallTask {
    void execute() throws PostInstallTaskException;
}