package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.util.Utils;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class NotInitializedException extends RuntimeException {

    public static @NonNull NotInitializedException of(@NonNull String name) {
        return new NotInitializedException(Utils.format("Not initialized {} ", requireNonNull(name, "name")));
    }

    public NotInitializedException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public NotInitializedException(@NonNull String message, @NonNull Throwable cause) {
        super(requireNonNull(message, "message"), requireNonNull(cause, "cause"));
    }
}