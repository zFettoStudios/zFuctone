package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public interface PlatformPlayerFactory {
    @Nullable PlatformPlayer build(@NonNull UUID uuid);
    @Nullable PlatformPlayer build(@NonNull Object rawPlayer);
}