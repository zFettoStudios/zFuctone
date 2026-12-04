package com.zfettostudios.zfuctone.model.value.destination;

import org.jspecify.annotations.NonNull;

public record BossBar(
    long duration,
    float health,
    net.kyori.adventure.bossbar.BossBar.@NonNull Overlay overlay,
    net.kyori.adventure.bossbar.BossBar.@NonNull Color color,
    boolean playBoosMusic,
    boolean createWorldFog,
    boolean darkenScreen
) implements Destination {
    public static final BossBar DEFAULT = new BossBar();

    public BossBar() {
        this(
            20L,
            1.0f,
            net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS,
            net.kyori.adventure.bossbar.BossBar.Color.PURPLE,
            false,
            false,
            false
        );
    }

    @Override
    public @NonNull Type type() {
        return Type.BOSS_BAR;
    }
}