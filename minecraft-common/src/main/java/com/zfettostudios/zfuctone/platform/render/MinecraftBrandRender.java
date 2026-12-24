package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPluginMessage;
import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.serializer.BrandPacketSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftBrandRender implements BrandRender {
    @Override
    public @NonNull BrandRender render(@NonNull
                                       PlatformUser recipient, @NonNull Component component) {
        if (!recipient.isConsole() || ((MinecraftUser) recipient).user().getChannel() == null) return this;

        String message = LegacyComponentSerializer.legacyAmpersand().serialize(component) + ValueConstant.LEGACY_RESET_STYLE;

        ((MinecraftUser) recipient).user().sendPacket(
            new WrapperPlayServerPluginMessage(ValueConstant.MINECRAFT_BRAND, BrandPacketSerializer.serialize(message)));

        return this;
    }
}
