package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record Toast(@NonNull String icon, @NonNull String description, @NonNull Style style) implements Destination {
    public static final Toast DEFAULT = new Toast();

    public Toast() {
        this("minecraft:diamond", "", Style.TASK);
    }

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