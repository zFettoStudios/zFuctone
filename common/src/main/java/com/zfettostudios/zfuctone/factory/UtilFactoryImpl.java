package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.util.GetMessage;
import com.zfettostudios.zfuctone.util.GetMessageImpl;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.util.lazy.LazyInstanceImpl;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class UtilFactoryImpl implements UtilFactory {
    @Override
    public <I> @NonNull LazyInstance.Builder<I> builderLazyInstance(@NonNull Class<I> type) {
        return new LazyInstanceImpl.BuilderImpl<>(type);
    }

    @Override
    public @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Class<I> type, @NonNull Supplier<I> supplierGet) {
        return LazyInstanceImpl.of(requireNonNull(type, "type"),
            requireNonNull(supplierGet, "supplierGet"), null);
    }

    @Override
    public @NonNull <I> LazyInstance<I> buildLazyInstance(@NonNull Class<I> type,
                                                          @NonNull Function<@NonNull ZFuctone, I> functionGet) {
        return LazyInstanceImpl.of(requireNonNull(type, "type"), null,
            requireNonNull(functionGet, "functionGet"));
    }

    @Override
    public GetMessage buildGetMessageOfPlayer(Function<@NonNull PlatformUser, @NonNull ListOrString> getMessage) {
        return new GetMessageImpl(requireNonNull(getMessage, "getMessage"), null);
    }

    @Override
    public GetMessage buildGetMessageOfLocalization(Function<@NonNull Localization, @NonNull ListOrString> getMessage) {
        return new GetMessageImpl(null, requireNonNull(getMessage, "getMessage"));
    }
}
