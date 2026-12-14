package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftChatRender implements ChatRender {
    @Override
    public @NonNull ChatRender render(@NonNull PlatformPlayer recipient, @NonNull Component message) {
        if (!recipient.isPlayer() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendMessage(message);
        return this;
    }
}
