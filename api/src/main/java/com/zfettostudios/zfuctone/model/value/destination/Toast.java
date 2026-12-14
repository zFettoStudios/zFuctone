package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Toast implements Destination {
    @Builder.Default private String icon = "minecraft:diamond";
    @Builder.Default private Style style = Style.GOAL;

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