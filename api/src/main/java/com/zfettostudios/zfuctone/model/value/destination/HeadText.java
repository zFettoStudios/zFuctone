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
    @Builder.Default private boolean visibleToSelf = true;
    @Builder.Default private boolean hideWhenSneaking = false;
    @Builder.Default private boolean filterIgnores = false;
    @Builder.Default private boolean movable = true;
    @Builder.Default private int row = 0;
    @Builder.Default private int maxCount = 1;
    private double distance;
    @Builder.Default private Times times = new Times(0, 0, 0);
    @Builder.Default private Modern modern = new Modern();

    @Override
    public @NonNull Type type() {
        return Type.HEAD_TEXT;
    }

    @Builder
    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Modern {
        @Builder.Default private boolean enable = true;
        @Builder.Default private boolean hasShadow = true;
        @Builder.Default private boolean seeThrough = false;
        @Builder.Default private boolean disableSeeThroughWhenSneaking = true;
        @Builder.Default private String background = "#00000040";
        @Builder.Default private float offsetX = 0F;
        @Builder.Default private float offsetY = 0.2F;
        @Builder.Default private float offsetZ = 0F;
        @Builder.Default private float scale = 1.0F;
        @Builder.Default private boolean scaleWithPlayer = false;
        @Builder.Default private float space = 0.3F;
        @Builder.Default private Billboard billboard = Billboard.CENTER;

        public enum Billboard {
            FIXED,
            VERTICAL,
            HORIZONTAL,
            CENTER
        }
    }
}