package com.github.polystyreeni.gamelauncher.log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Collectors;

import com.github.polystyreeni.gamelauncher.core.Constants;
import com.github.polystyreeni.gamelauncher.core.Destroyable;

/**
 * Extremely simple logger. Logs data to file. 
 * Also supports adding listeners to different log levels.
 */
public class Logger implements Destroyable {
    public enum LogLevel {
        POISON,     // Reserved for stopping logger, user cannot set this value
        TRACE,
        DEBUG,
        INFO,
        WARN,
        ERROR
    }

    private static final LogEntry POISON = new LogEntry(LogLevel.POISON, "POISON");

    // A terrible way for templating, but I guess it'll work here
    private static final String[] TEMPLATES = new String[] { "{0}", "{1}", "{2}", "{3}", "{4}", "{5}", "{6}", "{7}", "{8}", "{9}" };

    /** Whether to write logs to system.out */
    private static final boolean SYSTEM_PRINT = true;

    private static Logger instance;

    private final Thread loggerThread;
    private final BlockingQueue<LogEntry> logQueue = new LinkedBlockingQueue<>(200);
    private final List<LogInterceptor> logInterceptors = new CopyOnWriteArrayList<>();

    private volatile LogLevel logLevel = LogLevel.INFO;
    private volatile boolean stopped = false;

    public static final Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }

        return instance;
    }

    public Logger() {
        if (initFiles()) {
            this.loggerThread = new Thread(new LogQueueProcessor(), "LoggerWriter");
            this.loggerThread.start();
        } else {
            System.out.println("Logger not started because it could not be initialized properly!");
            this.loggerThread = null;
            stopped = true;
        }
    }

    @Override
    public void destroy() {
        if (this.stopped) {
            System.out.println("Already stopped");
            return;
        }

        this.stopped = true;
        try {
            this.logQueue.put(POISON);
            this.loggerThread.join();
        } catch (InterruptedException e) {
            System.out.println("Logger interrupted");
        }
    }

    /**
     * Sets the log level.
     * @param logLevel log level to set.
     */
    public void setLogLevel(LogLevel logLevel) {
        if (LogLevel.POISON == logLevel) {
            throw new IllegalArgumentException("Cannot set POISON as log level");
        }
        this.logLevel = logLevel;
    }

    public void trace(String msg, Object... parameters) {
        if (this.stopped || !shouldLog(LogLevel.TRACE, this.logLevel)) {
            return;
        }

        final LogEntry logEntry = createLogEntry(LogLevel.TRACE, msg, parameters);
        queueLogMessage(logEntry);
    }

    public void debug(String msg, Object... parameters) {
        if (this.stopped || !shouldLog(LogLevel.DEBUG, this.logLevel)) {
            return;
        }

        final LogEntry logEntry = createLogEntry(LogLevel.DEBUG, msg, parameters);
        queueLogMessage(logEntry);
    }

    public void info(String msg, Object... parameters) {
        if (this.stopped || !shouldLog(LogLevel.INFO, this.logLevel)) {
            return;
        }

        final LogEntry logEntry = createLogEntry(LogLevel.INFO, msg, parameters);
        queueLogMessage(logEntry);
    }

    public void warn(String msg, Object... parameters) {
        if (this.stopped || !shouldLog(LogLevel.WARN, this.logLevel)) {
            return;
        }

        final LogEntry logEntry = createLogEntry(LogLevel.WARN, msg, parameters);
        queueLogMessage(logEntry);
    }

    public void error(String msg, Object... parameters) {
        if (this.stopped || !shouldLog(LogLevel.ERROR, this.logLevel)) {
            return;
        }

        final LogEntry logEntry = createLogEntry(LogLevel.ERROR, msg, parameters);
        queueLogMessage(logEntry);
    }

    /**
     * Adds a log interceptor.
     * @param interceptor interceptor to add
     */
    public void addLogInterceptor(LogInterceptor interceptor) {
        this.logInterceptors.add(interceptor);
    }

    /**
     * Remotes a log interceptor
     * @param interceptor interceptor to remove
     * @return true if interceptor was removed
     */
    public boolean removeLogInterceptor(LogInterceptor interceptor) {
        return this.logInterceptors.remove(interceptor);
    }

    private boolean initFiles() {
        if (!Files.exists(Constants.LOG_DIRECTORY)) {
            // Create log directory
            final boolean dirCreated = Constants.LOG_DIRECTORY.toFile().mkdirs();
            if (!dirCreated) {
                System.out.println("Could not create log directory");
                return false;
            }
        }

        try {
            if (Files.exists(Constants.LOG_FILE_PATH)) {
                // Transfer contents of existing log file to prev log file
                Files.copy(Constants.LOG_FILE_PATH, Constants.LOG_FILE_PREV_PATH, StandardCopyOption.REPLACE_EXISTING);
                Files.delete(Constants.LOG_FILE_PATH);
            }

            Files.createFile(Constants.LOG_FILE_PATH);
            
        } catch (IOException e) {
            System.out.println("Could not prepare log file: " + e.getMessage());
            return false;
        }

        return true;
    }

    private static boolean shouldLog(LogLevel requestedLogLevel, LogLevel currentLogLevel) {
        return requestedLogLevel.ordinal() >= currentLogLevel.ordinal();
    }

    private LogEntry createLogEntry(LogLevel logLevel, String msgTemplate, Object... parameters) {
        if (parameters.length > 0) {
            Throwable exception;
            if (parameters[parameters.length - 1] instanceof Throwable t) {
                exception = t;
            } else {
                exception = null;
            }

            final String msg;
            if (parameters.length >= 1) {
                String formattedMsg = msgTemplate;
                for (int i = 0; i < Math.min(parameters.length, TEMPLATES.length); ++i) {
                    formattedMsg = formattedMsg.replace(TEMPLATES[i], Objects.toString(parameters[i], "null"));
                }
                msg = formattedMsg;
            } else {
                msg = msgTemplate;
            }
            return new LogEntry(logLevel, msg, exception);
        } else {
            return new LogEntry(logLevel, msgTemplate);
        }
    }

    private void queueLogMessage(LogEntry entry) {
        if (!this.logQueue.offer(entry)) {
            System.out.println("Failed to log message, logQueue is full");
        }

        if (SYSTEM_PRINT) {
            System.out.println(toFormattedLogMsg(entry));
        }

        for (LogInterceptor interceptor : logInterceptors) {
            // TODO: For safety, this could be done in a separate thread.
            // Otherwise the logger may freeze if whoever implements the interceptor
            // makes it blocking.
            if (shouldLog(entry.logLevel(), interceptor.getLogLevel())) {
                interceptor.onLogReceived(entry);
            }
        }
    }

    private static String toFormattedLogMsg(LogEntry logEntry) {
        final StringBuilder sb = new StringBuilder();
        sb.append(logEntry.instant().toString());
        sb.append(": ");
        sb.append("[").append(logEntry.logLevel()).append("] ");
        sb.append(logEntry.msg());

        if (logEntry.exception() != null) {
            sb.append(" ");
            sb.append(logEntry.exception().getMessage());
            sb.append(Arrays.stream(logEntry.exception().getStackTrace())
                .map(Object::toString)
                .collect(Collectors.joining(System.lineSeparator())));
        }

        return sb.toString();
    }

    private class LogQueueProcessor implements Runnable {
        /** Number of messages stored in memory, before messages are flushed to file */
        private static final int MESSAGE_BUFFER_SIZE = 20;

        private final List<LogEntry> buffer = new ArrayList<>(MESSAGE_BUFFER_SIZE);

        @Override
        public void run() {
            try {
                LogEntry entry;
                while (!(entry = logQueue.take()).equals(POISON)) {
                    this.buffer.add(entry);
                    if (this.buffer.size() >= MESSAGE_BUFFER_SIZE) {
                        writeToFile(this.buffer);
                        this.buffer.clear();
                    }
                }

                if (!this.buffer.isEmpty()) {
                    writeToFile(this.buffer);
                    this.buffer.clear();
                }

            } catch (InterruptedException e) {
                // NOP?
            }
        }

        private void writeToFile(List<LogEntry> entries) {
            final String logContent = entries.stream().map(Logger::toFormattedLogMsg)
                .collect(Collectors.joining(System.lineSeparator()));

            try {
                Files.writeString(Constants.LOG_FILE_PATH, logContent, StandardOpenOption.APPEND);
            } catch (IOException e) {
                if (SYSTEM_PRINT) {
                    System.out.println("Failed to write log contents to file: " + e.getMessage());
                }
            }
        }
    }

    public static record LogEntry(Instant instant, LogLevel logLevel, String msg, Throwable exception) {
        public LogEntry(LogLevel logLevel, String msg) {
            this(Instant.now(), logLevel, msg, null);
        }

        public LogEntry(LogLevel logLevel, String msg, Throwable exception) {
            this(Instant.now(), logLevel, msg, exception);
        }
    }
}