package com.zfettostudios.zfuctone.model.value.destination;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@NoArgsConstructor
public class ScreenText extends HeadText.Modern implements Destination {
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

    private @NonNull Times times = new Times(0, 0, 0);

    @Override
    public @NonNull Type type() {
        return Type.SCREEN_TEXT;
    }
}
