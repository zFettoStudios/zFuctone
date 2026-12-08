package com.zfettostudios.zfuctone.model.value;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@Getter
@Setter
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Range {
    private @NonNull Type type = Type.SERVER;
    private @Nullable String value = null;
    private int blocks = 0;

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