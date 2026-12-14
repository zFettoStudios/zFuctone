package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerListHeaderAndFooter;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftTabListRender implements TabListRender {
    @Override
    public @NonNull TabListRender renderHeader(@NonNull PlatformPlayer recipient, @NonNull Component component) {
        if (!recipient.isPlayer() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(
            new WrapperPlayServerPlayerListHeaderAndFooter(component, Component.empty()));
        return this;
    }

    @Override
    public @NonNull TabListRender renderFooter(@NonNull PlatformPlayer recipient, @NonNull Component component) {
        if (!recipient.isPlayer()) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(
            new WrapperPlayServerPlayerListHeaderAndFooter(Component.empty(), component));
        return this;
    }
}