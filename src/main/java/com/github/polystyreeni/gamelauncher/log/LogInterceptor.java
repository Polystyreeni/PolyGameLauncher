package com.github.polystyreeni.gamelauncher.log;

/**
 * Listener for log entries.
 */
public interface LogInterceptor {
    /**
     * Determines which log level entries will be intercepted.
     * @return minimum log levels to intercept.
     */
    Logger.LogLevel getLogLevel();

    /**
     * Action to perform when log entry is received. The log entry is always the same level or above
     * to getLogLevel().
     * @param entry log entry
     */
    void onLogReceived(Logger.LogEntry entry);
}