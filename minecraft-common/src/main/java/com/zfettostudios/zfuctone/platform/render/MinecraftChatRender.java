package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftChatRender implements ChatRender {
    @Override
    public @NonNull ChatRender render(@NonNull
                                      PlatformUser recipient, @NonNull Component message) {
        if (!recipient.isConsole() || ((MinecraftUser) recipient).user().getChannel() == null) return this;

        ((MinecraftUser) recipient).user().sendMessage(message);
        return this;
    }
}
