package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ActionBarRender {
    @NonNull ActionBarRender render(@NonNull
                                    PlatformUser recipient, @NonNull Component component, long stay);
}
