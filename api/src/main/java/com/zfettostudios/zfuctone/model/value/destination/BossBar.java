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
public class BossBar implements Destination {
    private @NonNull Times times = new Times();
    private float health = 1.0F;
    private net.kyori.adventure.bossbar.BossBar.@NonNull Overlay overlay = net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS;
    private net.kyori.adventure.bossbar.BossBar.@NonNull Color color = net.kyori.adventure.bossbar.BossBar.Color.BLUE;
    private boolean playBoosMusic = false;
    private boolean createWorldFog = false;
    private boolean darkenScreen = false;


    @Override
    public @NonNull Type type() {
        return Type.BOSS_BAR;
    }
}