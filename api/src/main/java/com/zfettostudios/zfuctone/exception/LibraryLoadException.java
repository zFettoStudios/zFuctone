package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;

public class LibraryLoadException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LibraryLoadException(@NonNull String message) {
        super(message);
    }

    public LibraryLoadException(@NonNull String message, @NonNull Throwable cause) {
        super(message, cause);
    }
}