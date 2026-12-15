package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.nio.file.Path;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class FileWriteException extends RuntimeException {

    public FileWriteException(@NonNull String file, @NonNull Throwable cause) {
        requireNonNull(file, "file");
        requireNonNull(cause, "cause");

        super(buildMessage(file, cause), cause);
    }

    public FileWriteException(@NonNull Path path, @NonNull Throwable cause) {
        requireNonNull(path, "path");
        requireNonNull(cause, "cause");

        super(buildMessage(path.toString(), cause), cause);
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