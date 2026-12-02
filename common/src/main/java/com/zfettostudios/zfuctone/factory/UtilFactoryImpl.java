package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.dispatcher.GetMessageImpl;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.util.lazy.LazyInstanceImpl;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;

public class UtilFactoryImpl implements UtilFactory {
    @Override
    public <I> LazyInstance.@NonNull Builder<I> builderLazyInstance(@NonNull Class<I> type) {
        return new LazyInstanceImpl.BuilderImpl<>(type);
    }

    @Override
    public @NonNull GetMessage buildGetMessageOfPlayer(@NonNull Function<@NonNull PlatformPlayer, @NonNull String> function) {
        return new GetMessageImpl(function, null);
    }

    @Override
    public @NonNull GetMessage buildGetMessageOfLocalization(@NonNull Function<@NonNull Localization, @NonNull String> function) {
        return new GetMessageImpl(null, function);
    }
}
