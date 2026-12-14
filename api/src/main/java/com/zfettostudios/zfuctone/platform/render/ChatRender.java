package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import net.kyori.adventure.text.Component;

public interface ChatRender {
   @NonNull ChatRender render(@NonNull PlatformPlayer recipient, @NonNull Component message);
}
