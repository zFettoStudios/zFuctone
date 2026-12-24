package com.zfettostudios.zfuctone.model.value.text;

import com.zfettostudios.zfuctone.annotation.NonNull;

public record HoverEvent(@NonNull Action action, @NonNull String value, Component content) {
    public static @NonNull HoverEvent showText(@NonNull Component text) {
        return new HoverEvent(Action.SHOW_TEXT, "", text);
    }

    public static @NonNull HoverEvent showItem(@NonNull String itemId) {
        return new HoverEvent(Action.SHOW_ITEM, itemId, null);
    }

    public static @NonNull HoverEvent showEntity(@NonNull String entityType, @NonNull String entityId, Component name) {
        return new HoverEvent(Action.SHOW_ENTITY, entityType + ":" + entityId, name);
    }

    public enum Action {
        SHOW_TEXT,
        SHOW_ITEM,
        SHOW_ENTITY
    }
}
