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
public class HeadText implements Destination {
    private boolean visibleToSelf;
    private boolean hideWhenSneaking;
    private boolean filterIgnores;
    private boolean movable;
    private int row;
    private int maxCount;
    private double distance;
    private Times times;
    private Modern modern;

    @Override
    public @NonNull Type type() {
        return Type.HEAD_TEXT;
    }

    public static class HeadTextBuilder {
        public @NonNull HeadText build() {
            if (times == null) times = new Times();
            if (modern == null) modern = Modern.builder().build();

            return new HeadText(visibleToSelf, hideWhenSneaking, filterIgnores, movable, row,
                maxCount, distance, times, modern);
        }
    }

    @Builder
    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor
    public static class Modern {
        private boolean enable;
        private boolean hasShadow;
        private boolean seeThrough;
        private boolean disableSeeThroughWhenSneaking;
        private String background;
        private float offsetX;
        private float offsetY;
        private float offsetZ;
        private float scale;
        private boolean scaleWithPlayer;
        private float space;
        private Billboard billboard;

        public static @NonNull Modern empty() {
            return new Modern(false, false, false, false,
                "", 0, 0, 0, 0, false, 0, Billboard.CENTER);
        }

        public static class ModernBuilder {
            public @NonNull Modern build() {
                if (background == null) background = "";
                if (billboard == null) billboard = Billboard.CENTER;

                return new Modern(enable, hasShadow, seeThrough, disableSeeThroughWhenSneaking,
                    background, offsetX, offsetY, offsetZ, scale, scaleWithPlayer, space, billboard);
            }
        }

        public enum Billboard {
            FIXED,
            VERTICAL,
            HORIZONTAL,
            CENTER
        }
    }
}
