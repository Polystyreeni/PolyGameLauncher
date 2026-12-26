package com.github.polystyreeni.gamelauncher.exception;

/**
 * Exception thrown when uncompressing the downloaded game data fails.
 */
public class DownloadProcessorException extends Exception {
    public DownloadProcessorException() {
        super();
    }

    public DownloadProcessorException(String msg) {
        super(msg);
    }

    public DownloadProcessorException(Throwable t) {
        super(t);
    }
}