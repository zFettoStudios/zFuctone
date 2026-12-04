package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record Title(@NonNull Type type, @NonNull String subtext, @NonNull Times times) implements Destination {
}