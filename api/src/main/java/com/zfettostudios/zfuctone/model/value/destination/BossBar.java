package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record BossBar(long duration, float health, net.kyori.adventure.bossbar.BossBar.Overlay overlay, net.kyori.adventure.bossbar.BossBar.Color color,
                      boolean playBoosMusic, boolean createWorldFog, boolean darkenScreen) implements Destination {
    @Override
    public @NonNull Type type() {
        return Type.BOSS_BAR;
    }
}
