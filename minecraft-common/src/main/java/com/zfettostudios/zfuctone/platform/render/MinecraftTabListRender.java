package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerListHeaderAndFooter;
import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftTabListRender implements TabListRender {
    @Override
    public @NonNull TabListRender renderHeader(@NonNull
                                               PlatformUser recipient, @NonNull Component component) {
        if (!recipient.isConsole() || ((MinecraftUser) recipient).user().getChannel() == null) return this;

        ((MinecraftUser) recipient).user().sendPacket(
            new WrapperPlayServerPlayerListHeaderAndFooter(component, Component.empty()));
        return this;
    }

    @Override
    public @NonNull TabListRender renderFooter(@NonNull
                                               PlatformUser recipient, @NonNull Component component) {
        if (!recipient.isConsole()) return this;

        ((MinecraftUser) recipient).user().sendPacket(
            new WrapperPlayServerPlayerListHeaderAndFooter(Component.empty(), component));
        return this;
    }
}