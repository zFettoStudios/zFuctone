package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.Component;

public interface ScreenTextRender {
    @NonNull ScreenTextRender render(@NonNull PlatformPlayer recipient, @NonNull Component message,
                                     @NonNull ScreenText screenText);
}