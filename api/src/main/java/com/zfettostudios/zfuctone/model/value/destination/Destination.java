package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Destination {
    static @NonNull Destination empty() {
        return new Impl(Type.CHAT);
    }

    static @NonNull Destination build(@NonNull Type type) {
        return new Impl(type);
    }

    @NonNull Type type();

    enum Type {
        ACTION_BAR,
        BOSS_BAR,
        BRAND,
        CHAT,
        TITLE,
        TAB_HEADER,
        TAB_FOOTER,
        TOAST,
        HEAD_TEXT,
        SCREEN_TEXT
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor
    class Impl implements Destination {
        private Type type;
    }
}