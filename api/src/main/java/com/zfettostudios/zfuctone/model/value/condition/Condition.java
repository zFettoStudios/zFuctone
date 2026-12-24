package com.zfettostudios.zfuctone.model.value.condition;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Condition {
    boolean enable();
    @NonNull Type type();

    static @NonNull Condition empty() {
        return new Impl(false, Type.DEFAULT, "");
    }

    enum Type {
        DEFAULT,
        PERMISSION,
        BLOCK_RANGE,
        WORLD_NAME,
        WORLD_TYPE,
        SERVER_NAME,
        GAME_MODE,
        EDITION,
        VERSION,
        PROTOCOL_VERSION
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor
    class Impl implements Condition {
        private boolean enable;
        private Type type;
        private String value;
    }
}
