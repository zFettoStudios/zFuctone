package com.zfettostudios.zfuctone.model.value.destination;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class ScreenText extends HeadText.Modern implements Destination {
    @Builder
    public ScreenText(
        boolean enable,
        @NonNull Times times,
        boolean hasShadow,
        boolean seeThrough,
        boolean disableSeeThroughWhenSneaking,
        @NonNull String background,
        float offsetX,
        float offsetY,
        float offsetZ,
        float scale,
        boolean scaleWithPlayer,
        float space,
        @NonNull Billboard billboard
    ) {
        super(
            enable,
            hasShadow,
            seeThrough,
            disableSeeThroughWhenSneaking,
            background,
            offsetX,
            offsetY,
            offsetZ,
            scale,
            scaleWithPlayer,
            space,
            billboard
        );

        this.times = times;
    }

    private Times times;

    @Override
    public @NonNull Type type() {
        return Type.SCREEN_TEXT;
    }

    public static class ScreenTextBuilder {
        public @NonNull ScreenText build() {
            if (times == null) times = new Times(0, 0, 0);
            if (background == null) background = "#00000040";
            if (billboard == null) billboard = Billboard.CENTER;

            return new ScreenText(enable, times, hasShadow, seeThrough, disableSeeThroughWhenSneaking,
                background, offsetX, offsetY, offsetZ, scale, scaleWithPlayer, space, billboard);
        }
    }
}
