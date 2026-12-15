package com.zfettostudios.zfuctone.util;

import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;

public interface GetMessage {
    @NonNull ValueString apply(@NonNull PlatformPlayer player);

    static @NonNull GetMessage ofPlayer(@NonNull Function<@NonNull PlatformPlayer, @NonNull ValueString> getMessage) {
        return FactoryProvider.utilFactory().buildGetMessageOfPlayer(getMessage);
    }

    static @NonNull GetMessage ofLocalization(@NonNull Function<@NonNull Localization, @NonNull ValueString> getMessage) {
        return FactoryProvider.utilFactory().buildGetMessageOfLocalization(getMessage);
    }
}
