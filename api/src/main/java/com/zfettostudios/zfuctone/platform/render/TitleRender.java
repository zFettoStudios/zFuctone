package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.destination.Times;

public interface TitleRender {
    @NonNull TitleRender render(@NonNull
                                PlatformUser recipient, @NonNull Component title,
                                @NonNull Component subtitle, @NonNull Times times);
}
