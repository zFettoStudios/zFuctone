package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.platform.cloud.parser.PlayerParser;
import com.zfettostudios.zfuctone.platform.cloud.parser.WorldParser;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;

import java.util.UUID;

public interface GeneralFactory {
    @Nullable PlatformPlayer buildPlatformPlayer(@NonNull UUID uuid);
    @Nullable PlatformPlayer buildPlatformPlayer(@NonNull Object rawPlayer);

    @NonNull PlayerParser buildPlayerParser();
    @NonNull WorldParser buildWorldParser();

    @NonNull TextColor buildTextColorPermanent(int hex, @NonNull String name);
    @NonNull TextColor buildTextColor(int hex, @NonNull String name);
}