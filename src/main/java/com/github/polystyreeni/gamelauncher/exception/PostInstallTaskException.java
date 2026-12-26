package com.github.polystyreeni.gamelauncher.exception;

/**
 * Exception thrown when PostInstallTask fails.
 */
public class PostInstallTaskException extends Exception {
    public PostInstallTaskException() {
        super();
    }

    public PostInstallTaskException(String msg) {
        super(msg);
    }

    public PostInstallTaskException(Throwable t) {
        super(t);
    }
}