package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.Component;

public interface BossBarRender {
    @NonNull BossBarRender render(@NonNull
                                  PlatformUser recipient, @NonNull Component component,
                                  @NonNull BossBar bossBar);
}
