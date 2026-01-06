package com.practise.Practise.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Logging {

    // Create logger instance for this class
    private static final Logger logger = LogManager.getLogger(Logging.class);

    // Info Log
    public static void info(String message) {
        logger.info(message);
    }

    // Debug Log
    public static void debug(String message) {
        logger.debug(message);
    }

    // Warn Log
    public static void warn(String message) {
        logger.warn(message);
    }

    // Error Log
    public static void error(String message) {
        logger.error(message);
    }

    // Error Log with Exception
    public static void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }

    // Trace Log
    public static void trace(String message) {
        logger.trace(message);
    }
}
