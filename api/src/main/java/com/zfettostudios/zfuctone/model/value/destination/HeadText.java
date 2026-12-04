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
    public static final HeadText DEFAULT = new HeadText();

    public HeadText() {
        this(false, false, false, false, 0, 1, 16.0, 0L, new Modern());
    }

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
        long animationTime,
        float offsetX,
        float offsetY,
        float offsetZ,
        float scale,
        boolean scaleWithPlayer,
        float space,
        @NonNull Billboard billboard
    ) {

        public Modern() {
            this(false, false, false, false, "#00000040", 0, 0f, 0f, 0f, 1f, false, 0f, Billboard.CENTER);
        }

        public enum Billboard {
            FIXED,
            VERTICAL,
            HORIZONTAL,
            CENTER
        }
    }
}