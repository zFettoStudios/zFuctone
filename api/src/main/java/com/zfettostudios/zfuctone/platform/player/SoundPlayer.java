package com.zfettostudios.zfuctone.platform.player;

import com.zfettostudios.zfuctone.model.value.Sound;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface SoundPlayer {
    @NonNull SoundPlayer play(@NonNull
                              PlatformUser recipient, @NonNull Sound sound);
}