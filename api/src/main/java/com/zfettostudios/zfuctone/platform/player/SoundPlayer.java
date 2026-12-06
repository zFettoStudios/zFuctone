package com.zfettostudios.zfuctone.platform.player;

import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;

public interface SoundPlayer {
    @NonNull SoundPlayer play(@NonNull PlatformPlayer recipient, @NonNull SoundSetting sound);
}