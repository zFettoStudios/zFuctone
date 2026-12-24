package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface TabListRender {
    @NonNull TabListRender renderHeader(@NonNull
                                        PlatformUser recipient, @NonNull Component component);
    @NonNull TabListRender renderFooter(@NonNull
                                        PlatformUser recipient, @NonNull Component component);
}
