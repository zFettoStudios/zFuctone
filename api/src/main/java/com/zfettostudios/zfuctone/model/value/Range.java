package com.zfettostudios.zfuctone.model.value;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record Range(@NonNull Type type, @Nullable String value, int blocks) {
    public static final Range DEFAULT = new Range(Type.SERVER, null, -1);

    public enum Type {
        PERMISSION,
        WORLD_TYPE,
        WORLD_NAME,
        PROXY,
        SERVER,
        PLAYER,
        BLOCKS
    }
}