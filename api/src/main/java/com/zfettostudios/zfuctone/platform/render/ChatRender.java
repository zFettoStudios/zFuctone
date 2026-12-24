package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.Component;

public interface ChatRender {
   @NonNull ChatRender render(@NonNull
                              PlatformUser recipient, @NonNull Component message);
}
