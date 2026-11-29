package com.zfettostudios.zfuctone.library;

import java.lang.System.Logger;

final class LibraryLogger {
    private final Logger logger = System.getLogger("com.zfettostudios.zfuctone.library");
    private volatile Logger.Level level = Logger.Level.INFO;

    Logger.Level level() {
        return level;
    }

    void level(Logger.Level level) {
        this.level = level;
    }

    void log(Logger.Level level, String message) {
        log(level, message, null);
    }

    void log(Logger.Level level, String message, Throwable throwable) {
        if (level.getSeverity() < this.level.getSeverity()) return;

        logger.log(level, message, throwable);
    }
}
