package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.LazyInstance;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

public interface UtilFactory {
    <I> LazyInstance.@NonNull Builder<I> builderLazyInstance(@NonNull Class<I> type);
    @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Supplier<@NonNull I> supplierGet);
    @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Function<@NonNull ZFuctone, @NonNull I> functionGet);

    @NonNull GetMessage buildGetMessageOfPlayer(@NonNull Function<@NonNull PlatformPlayer, @NonNull String> function);
    @NonNull GetMessage buildGetMessageOfLocalization(@NonNull Function<@NonNull Localization, @NonNull String> function);
}
