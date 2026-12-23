package com.github.polystyreeni.gamelauncher.exception;

/**
 * Excepion thrown when an invalid game version is received.
 */
public class InvalidVersionException extends Exception {
    public InvalidVersionException() {
        super();
    }

    public InvalidVersionException(Exception e) {
        super(e);
    }
}
