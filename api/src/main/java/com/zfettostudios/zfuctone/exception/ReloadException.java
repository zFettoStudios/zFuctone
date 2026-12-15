package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ReloadException extends Exception {

    public ReloadException(@NonNull Throwable cause) {
        super(requireNonNull(cause, "cause"));
    }

    public ReloadException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }

    public ReloadException(@NonNull String message, @NonNull Throwable cause) {
        super(requireNonNull(message, "message"), requireNonNull(cause, "cause"));
    }
}