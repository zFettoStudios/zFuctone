package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;

import java.nio.file.Path;

import static java.util.Objects.requireNonNull;

public class FileLoadException extends RuntimeException {

    public FileLoadException(@NonNull String file, @NonNull Throwable cause) {
        super(buildMessage(requireNonNull(file, "file"), requireNonNull(cause, "cause")), cause);
    }

    public FileLoadException(@NonNull Path path, @NonNull Throwable cause) {
        super(buildMessage(requireNonNull(path, "path").toString(), requireNonNull(cause, "cause")),
            cause);
    }

    public FileLoadException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    private static String buildMessage(@NonNull String target, @NonNull Throwable cause) {
        String detail = cause.getMessage();
        return detail == null || detail.isBlank()
            ? "Failed to read " + target
            : "Failed to read " + target + ": " + detail;
    }
}