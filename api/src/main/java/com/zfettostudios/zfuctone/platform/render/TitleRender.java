package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;
import com.zfettostudios.zfuctone.model.value.destination.Times;

public interface TitleRender {
    @NonNull TitleRender render(@NonNull PlatformPlayer recipient, @NonNull Component title,
                                @NonNull Component subTitle, @NonNull Times times);
}
