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
    private Times times;
    private float health;
    private Overlay overlay;
    private Color color;
    private boolean playBoosMusic;
    private boolean createWorldFog;
    private boolean darkenScreen;

    @Override
    public @NonNull Type type() {
        return Type.BOSS_BAR;
    }

    public static class BossBarBuilder {
        public @NonNull BossBar build() {
            if (times == null) times = new Times();
            if (overlay == null) overlay = Overlay.PROGRESS;
            if (color == null) color = Color.BLUE;

            return new BossBar(times, health, overlay, color, playBoosMusic, createWorldFog, darkenScreen);
        }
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
