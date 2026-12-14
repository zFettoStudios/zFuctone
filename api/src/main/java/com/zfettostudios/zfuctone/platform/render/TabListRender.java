package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface TabListRender {
    @NonNull TabListRender renderHeader(@NonNull PlatformPlayer recipient, @NonNull Component component);
    @NonNull TabListRender renderFooter(@NonNull PlatformPlayer recipient, @NonNull Component component);
}
