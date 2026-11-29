package com.gearshare.util;

import java.io.IOException;
import java.util.logging.*;

/**
 * Unit 3: Centralized Logging Framework using java.util.logging.
 * Sets up both formatted Console output and rotating File logging.
 */
public class LoggerUtil {
    private static final Logger rootLogger = Logger.getLogger("com.gearshare");
    private static boolean initialized = false;

    public static synchronized void setupLogger() {
        if (initialized) return;

        try {
            rootLogger.setLevel(Level.INFO);
            rootLogger.setUseParentHandlers(false);

            // 1. Console Handler with clean formatting
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.INFO);
            consoleHandler.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    return String.format("[%1$tF %1$tT] [%2$-7s] %3$s %n",
                            record.getMillis(), record.getLevel().getName(), record.getMessage());
                }
            });
            rootLogger.addHandler(consoleHandler);

            // 2. File Handler writing to gearshare-system.log (Character/Byte stream)
            FileHandler fileHandler = new FileHandler("gearshare-system.log", 1024 * 1024, 3, true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(fileHandler);

            initialized = true;
            rootLogger.info("GearShare Logging System Initialized. Target log file: gearshare-system.log");
        } catch (IOException e) {
            System.err.println("Could not initialize FileHandler for logging: " + e.getMessage());
        }
    }

    public static Logger getLogger(Class<?> clazz) {
        if (!initialized) setupLogger();
        return Logger.getLogger(clazz.getName());
    }
}
