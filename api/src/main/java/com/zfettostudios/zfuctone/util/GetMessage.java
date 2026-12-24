package com.zfettostudios.zfuctone.util;

import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;

public interface GetMessage {
    @NonNull
    ListOrString apply(@NonNull
                               PlatformUser player);

    static @NonNull GetMessage ofPlayer(@NonNull Function<@NonNull PlatformUser, @NonNull ListOrString> getMessage) {
        return FactoryProvider.utilFactory().buildGetMessageOfPlayer(getMessage);
    }

    static @NonNull GetMessage ofLocalization(@NonNull Function<@NonNull Localization, @NonNull ListOrString> getMessage) {
        return FactoryProvider.utilFactory().buildGetMessageOfLocalization(getMessage);
    }
}
