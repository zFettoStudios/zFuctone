package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record HeadText(
    boolean visibleToSelf,
    boolean hideWhenSneaking,
    boolean filterIgnores,
    boolean movable,
    int row,
    int maxCount,
    double distance,
    long lifeTime,
    @NonNull Modern modern
) implements Destination {
    @Override
    public @NonNull Type type() {
        return Type.HEAD_TEXT;
    }

    public record Modern(
        boolean enable,
        boolean hasShadow,
        boolean seeThrough,
        boolean disableSeeThroughWhenSneaking,
        @NonNull String background,
        int animationTime,
        float offsetX,
        float offsetY,
        float offsetZ,
        float scale,
        boolean scaleWithPlayer,
        float space,
        @NonNull Billboard billboard
    ) {
        public enum Billboard {
            FIXED,
            VERTICAL,
            HORIZONTAL,
            CENTER
        }
    }
}
