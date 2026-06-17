package com.docsyncer;

import java.util.logging.Logger;

/**
 * Centralised warning logger for the doc-syncer tool.
 * Wraps {@link java.util.logging.Logger} and emits WARNING-level messages
 * for missing or malformed Javadoc. Never throws exceptions.
 */
public class WarningLogger {

    private static final Logger LOGGER = Logger.getLogger(WarningLogger.class.getName());

    /**
     * Logs a WARNING message without halting processing.
     *
     * @param message human-readable description of the warning
     */
    public void warn(String message) {
        LOGGER.warning(message);
    }

    /**
     * Logs an ERROR-level message (SEVERE in JUL).
     *
     * @param message human-readable description of the error
     */
    public void error(String message) {
        LOGGER.severe(message);
    }
}
