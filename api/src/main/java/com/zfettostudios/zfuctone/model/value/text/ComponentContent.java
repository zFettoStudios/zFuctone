package com.zfettostudios.zfuctone.model.value.text;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;

public sealed interface ComponentContent permits
    ComponentContent.Keybind,
    ComponentContent.Translatable,
    ComponentContent.Score,
    ComponentContent.Selector,
    ComponentContent.Nbt {

    record Keybind(@NonNull String key) implements ComponentContent {}

    record Translatable(@NonNull String key, String fallback, @NonNull List<Component> args) implements ComponentContent {}

    record Score(@NonNull String name, @NonNull String objective) implements ComponentContent {}

    record Selector(@NonNull String pattern, Component separator) implements ComponentContent {}

    record Nbt(@NonNull String path, @NonNull String source, boolean interpret, Component separator) implements ComponentContent {}
}
