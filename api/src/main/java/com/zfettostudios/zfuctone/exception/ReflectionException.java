package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import static java.util.Objects.requireNonNull;

public class ReflectionException extends RuntimeException {

    public ReflectionException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public ReflectionException(@NonNull String message, @Nullable Throwable cause) {
        super(requireNonNull(message, "message"), requireNonNull(cause, "cause"));
    }
}
