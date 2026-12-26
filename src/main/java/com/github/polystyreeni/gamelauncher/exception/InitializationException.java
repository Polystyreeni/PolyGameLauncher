package com.github.polystyreeni.gamelauncher.exception;

/**
 * Exception thrown when application initialization fails.
 */
public class InitializationException extends Exception {
    public InitializationException() {
        super();
    }

    public InitializationException(String msg) {
        super(msg);
    }

    public InitializationException(Throwable t) {
        super(t);
    }
}