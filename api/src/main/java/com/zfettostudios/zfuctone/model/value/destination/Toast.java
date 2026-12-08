package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Toast implements Destination {
    private @NonNull String icon = "minecraft:diamond";
    private @NonNull Style style = Style.GOAL;

    @Override
    public @NonNull Type type() {
        return Type.TOAST;
    }

    public enum Style {
        TASK,
        GOAL,
        CHALLENGE
    }
}