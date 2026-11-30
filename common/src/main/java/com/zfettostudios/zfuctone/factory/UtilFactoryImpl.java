package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.dispatcher.GetMessageImpl;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.LazyInstance;
import com.zfettostudios.zfuctone.util.LazyInstanceImpl;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

public class UtilFactoryImpl implements UtilFactory {
    @Override
    public <I> LazyInstance.@NonNull Builder<I> builderLazyInstance(@NonNull Class<I> type) {
        return new LazyInstanceImpl.BuilderImpl<>();
    }

    @Override
    public @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Supplier<I> supplierGet) {
        return new LazyInstanceImpl<>(supplierGet, null, true);
    }

    @Override
    public @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Function<@NonNull ZFuctone, I> functionGet) {
        return new LazyInstanceImpl<>(null, functionGet, true);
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
