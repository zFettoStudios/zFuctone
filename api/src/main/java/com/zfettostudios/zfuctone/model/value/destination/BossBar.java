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
public class BossBar implements Destination {
    @Builder.Default private Times times = new Times();
    @Builder.Default private float health = 1.0F;
    @Builder.Default private Overlay overlay = Overlay.PROGRESS;
    @Builder.Default private Color color = Color.BLUE;
    @Builder.Default private boolean playBoosMusic = false;
    @Builder.Default private boolean createWorldFog = false;
    @Builder.Default private boolean darkenScreen = false;


    @Override
    public @NonNull Type type() {
        return Type.BOSS_BAR;
    }

    public enum Overlay {
        PROGRESS,
        NOTCHED_6,
        NOTCHED_10,
        NOTCHED_12,
        NOTCHED_20
    }

    public enum Color {
        PINK,
        BLUE,
        RED,
        GREEN,
        YELLOW,
        PURPLE,
        WHITE
    }
}