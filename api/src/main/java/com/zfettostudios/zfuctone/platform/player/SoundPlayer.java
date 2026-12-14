package com.zfettostudios.zfuctone.platform.player;

import com.zfettostudios.zfuctone.model.value.Sound;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface SoundPlayer {
    @NonNull SoundPlayer play(@NonNull PlatformPlayer recipient, @NonNull Sound sound);
}