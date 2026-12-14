package com.zfettostudios.zfuctone.exception;

import com.zfettostudios.zfuctone.annotation.NonNull;

import static java.util.Objects.requireNonNull;

public class InvalidTypeException extends RuntimeException {

    public InvalidTypeException(@NonNull Class<?> target) {
        super("Invalid type \"" + requireNonNull(target, "target").getName() + "\"");
    }

    public InvalidTypeException(@NonNull String message) {
        super(requireNonNull(message, "message"));
    }
}