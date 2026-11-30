package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ReflectionException extends RuntimeException {
    public ReflectionException(@NonNull String message) {
        super(message);
    }

    public ReflectionException(@NonNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}
