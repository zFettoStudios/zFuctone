package com.zfettostudios.zfuctone.model.value.destination;

import com.zfettostudios.zfuctone.provider.FactoryProvider;
import org.jspecify.annotations.NonNull;

public interface Destination {
    Destination DEFAULT = build();

    static @NonNull Destination build(@NonNull Type type) {
        return FactoryProvider.modelFactory().buildDestinationValue(type);
    }

    static @NonNull Destination build() {
        return FactoryProvider.modelFactory().buildDestinationValue(Type.CHAT);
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
}