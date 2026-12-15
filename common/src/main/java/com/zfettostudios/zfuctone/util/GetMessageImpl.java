package com.zfettostudios.zfuctone.util;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.constant.type.LocalizationType;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@RequiredArgsConstructor
public class GetMessageImpl implements GetMessage {
    private static final LazyInstance<FileFacade> fileFacade = LazyInstance.build(FileFacade.class,
        ZFuctone::fileFacade);

    private final Function<PlatformPlayer, String> playerFunction;
    private final Function<Localization, String> localizationFunction;

    @Override
    public @NonNull String apply(@NonNull PlatformPlayer player) {
        requireNonNull(player, "player");

        if (playerFunction != null) return playerFunction.apply(player);

        if (localizationFunction == null) return "";

        Localization localization = fileFacade.get().localizationOrDefault(player.getLocale(), LocalizationType.PLAYER);
        if (localization == null) return "";

        return localizationFunction.apply(localization);
    }
}
