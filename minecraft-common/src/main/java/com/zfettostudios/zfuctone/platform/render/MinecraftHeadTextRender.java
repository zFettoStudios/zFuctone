package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftHeadTextRender implements HeadTextRender {
    @Override
    public @NonNull HeadTextRender render(@NonNull PlatformPlayer recipient, @NonNull Component message,
                                          @NonNull HeadText headText) {
        return this;
    }
}
