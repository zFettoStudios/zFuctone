package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;
import net.kyori.adventure.text.Component;

public interface HeadTextRender {
    @NonNull HeadTextRender render(@NonNull PlatformPlayer recipient, @NonNull Component message,
                                   @NonNull HeadText headText);
}