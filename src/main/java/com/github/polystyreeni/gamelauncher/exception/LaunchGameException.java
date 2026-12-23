package com.github.polystyreeni.gamelauncher.exception;

public class LaunchGameException extends Exception {
    public LaunchGameException() {
        super();
    }

    public LaunchGameException(String msg) {
        super(msg);
    }

    public LaunchGameException(Throwable t) {
        super(t);
    }
}