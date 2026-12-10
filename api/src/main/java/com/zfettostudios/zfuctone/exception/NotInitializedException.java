package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.util.StringUtil;
import org.jspecify.annotations.NonNull;

import static java.util.Objects.requireNonNull;

public class NotInitializedException extends RuntimeException {

    public static @NonNull NotInitializedException of(@NonNull String name) {
        return new NotInitializedException(StringUtil.format("Not initialized {} ", name));
    }

    public NotInitializedException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public NotInitializedException(@NonNull String message, @NonNull Throwable cause) {
        super(requireNonNull(message, "message"), requireNonNull(cause, "cause"));
    }
}