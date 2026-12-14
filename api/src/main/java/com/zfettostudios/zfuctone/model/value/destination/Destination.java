package com.zfettostudios.zfuctone.model.value.destination;

import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Destination {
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