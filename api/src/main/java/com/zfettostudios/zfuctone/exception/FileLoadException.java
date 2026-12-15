package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.nio.file.Path;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class FileLoadException extends RuntimeException {

    public FileLoadException(@NonNull String file, @NonNull Throwable cause) {
        requireNonNull(file, "file");
        requireNonNull(cause, "cause");

        super(buildMessage(file, cause));
    }

    public FileLoadException(@NonNull Path path, @NonNull Throwable cause) {
        requireNonNull(path, "path");
        requireNonNull(cause, "cause");

        super(buildMessage(path.toString(), cause), cause);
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