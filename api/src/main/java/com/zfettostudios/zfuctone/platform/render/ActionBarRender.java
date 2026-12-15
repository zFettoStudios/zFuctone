package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ActionBarRender {
    @NonNull ActionBarRender render(@NonNull PlatformPlayer recipient, @NonNull Component component, long stay);
}
