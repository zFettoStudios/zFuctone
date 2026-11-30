package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.Serial;

public class ReflectionException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ReflectionException(@NonNull String message) {
        super(message);
    }

    public ReflectionException(@NonNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
