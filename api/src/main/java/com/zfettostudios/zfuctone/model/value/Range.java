package com.zfettostudios.zfuctone.model.value;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Range {
    @Builder.Default private Type type = Type.SERVER;
    @Builder.Default private @Nullable String value = null;
    @Builder.Default private int blocks = 0;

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