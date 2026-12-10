package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public class MinecraftScreenTextRender implements ScreenTextRender {
    @Override
    public @NonNull ScreenTextRender render(@NonNull PlatformPlayer recipient, @NonNull Component message,
                                            @NonNull ScreenText screenText) {
        return this;
    }
}
