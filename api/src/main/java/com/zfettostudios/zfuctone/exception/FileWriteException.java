package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;

import java.nio.file.Path;

import static java.util.Objects.requireNonNull;

public class FileWriteException extends RuntimeException {

    public FileWriteException(@NonNull String file, @NonNull Throwable cause) {
        super(buildMessage(requireNonNull(file, "file"), requireNonNull(cause, "cause")), cause);
    }

    public FileWriteException(@NonNull Path path, @NonNull Throwable cause) {
        super(buildMessage(requireNonNull(path, "path").toString(), requireNonNull(cause, "cause")),
            cause);
    }

    public FileWriteException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    private static String buildMessage(@NonNull String target, @NonNull Throwable cause) {
        String detail = cause.getMessage();
        return detail == null || detail.isBlank()
            ? "Failed to write " + target
            : "Failed to write " + target + ": " + detail;
    }
}