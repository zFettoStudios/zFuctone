package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record Title(@NonNull Type type, @NonNull String subtitle, @NonNull Times times) implements Destination {

    public Title(@NonNull Type type) {
        this(type, "", new Times());
    }

    public Title() {
        this(Type.TITLE, "", new Times());
    }
}