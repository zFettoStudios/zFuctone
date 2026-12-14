package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;

import static java.util.Objects.requireNonNull;

public class LibraryLoadException extends RuntimeException {

    public LibraryLoadException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public LibraryLoadException(@NonNull String message, @NonNull Throwable cause) {
        super(requireNonNull(message, "message"), requireNonNull(cause, "cause"));
    }
}