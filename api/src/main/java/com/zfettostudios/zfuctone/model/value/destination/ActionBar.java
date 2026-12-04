package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record ActionBar(@NonNull Times times) implements Destination {
    @Override
    public @NonNull Type type() {
        return Type.ACTION_BAR;
    }
}
