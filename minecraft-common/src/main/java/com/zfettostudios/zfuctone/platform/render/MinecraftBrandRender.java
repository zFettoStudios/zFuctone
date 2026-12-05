package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPluginMessage;
import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.serializer.BrandPacketSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.jspecify.annotations.NonNull;

public class MinecraftBrandRender implements BrandRender {
    @Override
    public @NonNull BrandRender render(@NonNull PlatformPlayer recipient, @NonNull Component component) {
        if (recipient.isConsole() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(new WrapperPlayServerPluginMessage(ValueConstant.MINECRAFT_BRAND,
            BrandPacketSerializer.serialize(LegacyComponentSerializer.legacySection()
                .serialize(component) + ValueConstant.LEGACY_RESET_STYLE)));

        return this;
    }
}
