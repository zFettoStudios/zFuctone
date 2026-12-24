package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftTitleRender implements TitleRender {
    @Override
    public @NonNull TitleRender render(@NonNull
                                       PlatformUser recipient, @NonNull Component title,
                                       @NonNull Component subTitle, @NonNull Times times) {
        if (!recipient.isConsole() || ((MinecraftUser) recipient).user().getChannel() == null) return this;

        ((MinecraftUser) recipient).user().sendTitle(title, subTitle, Math.toIntExact(times.fadeIn()),
            Math.toIntExact(times.stay()), Math.toIntExact(times.fadeOut()));

        return this;
    }
}
