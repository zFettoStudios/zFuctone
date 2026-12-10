package com.zfettostudios.zfuctone.exception;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

public class ReflectionException extends RuntimeException {

    public ReflectionException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public ReflectionException(@NonNull String message, @Nullable Throwable cause) {
        super(requireNonNull(message, "message"), cause);
    }
}
