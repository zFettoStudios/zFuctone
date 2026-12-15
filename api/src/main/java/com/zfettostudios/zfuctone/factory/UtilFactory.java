package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.util.GetMessage;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

public interface UtilFactory {
    <I> @NonNull LazyInstance.Builder<I> builderLazyInstance(@NonNull Class<I> type);
    <I> @NonNull LazyInstance<I> buildLazyInstance(@NonNull Class<I> type, @NonNull Supplier<@NonNull I> getInstance);
    <I> @NonNull LazyInstance<I> buildLazyInstance(@NonNull Class<I> type,
                                                   @NonNull Function<@NonNull ZFuctone, @NonNull I> getInstance);

    @NonNull GetMessage buildGetMessageOfPlayer(@NonNull Function<@NonNull PlatformPlayer,
        @NonNull ValueString> getMessage);
    @NonNull GetMessage buildGetMessageOfLocalization(@NonNull Function<@NonNull Localization,
        @NonNull ValueString> getMessage);
}
