package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record Toast(@NonNull String icon, @NonNull String subtext, @NonNull Style style) implements Destination {
    @Override
    public @NonNull Type type() {
        return Type.TOAST;
    }

    public enum Style {
        TASK,
        GOAL,
        CHALLENGE
    }
}