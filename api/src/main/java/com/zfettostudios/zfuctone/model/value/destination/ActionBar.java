package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record ActionBar(@NonNull Times times) implements Destination {
    public static final ActionBar DEFAULT = new ActionBar();

    public ActionBar() {
        this(new Times());
    }

    @Override
    public @NonNull Type type() {
        return Type.ACTION_BAR;
    }
}
