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
public class HeadText implements Destination {
    private boolean visibleToSelf = true;
    private boolean hideWhenSneaking = false;
    private boolean filterIgnores = false;
    private boolean movable = true;
    private int row = 0;
    private int maxCount = 1;
    private double distance;
    private @NonNull Times times = new Times(0, 0, 0);
    private @NonNull Modern modern = new Modern();

    @Override
    public @NonNull Type type() {
        return Type.HEAD_TEXT;
    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Modern {
        private boolean enable = true;
        private boolean hasShadow = true;
        private boolean seeThrough = false;
        private boolean disableSeeThroughWhenSneaking = true;
        private @NonNull String background = "#00000040";
        private float offsetX = 0F;
        private float offsetY = 0.2F;
        private float offsetZ = 0F;
        private float scale = 1.0F;
        private boolean scaleWithPlayer = false;
        private float space = 0.3F;
        private @NonNull Billboard billboard = Billboard.CENTER;

        public enum Billboard {
            FIXED,
            VERTICAL,
            HORIZONTAL,
            CENTER
        }
    }
}