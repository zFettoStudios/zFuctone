package com.zfettostudios.zfuctone.util.lazy;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

public interface LazyInstance<T> {
    @NonNull T get();

    static @NonNull <I> Builder<I> builder(@NonNull Class<I> type) {
        return FactoryProvider.utilFactory().builderLazyInstance(type);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Class<I> type, @NonNull Supplier<@NonNull I> supplierGet) {
        return FactoryProvider.utilFactory().buildLazyInstance(type, supplierGet);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Class<I> type,
                                              @NonNull Function<@NonNull ZFuctone, @NonNull I> functionGet) {
        return FactoryProvider.utilFactory().buildLazyInstance(type, functionGet);
    }

    interface Builder<T> {
        @NonNull Builder<T> get(@NonNull Supplier<@NonNull T> supplierGet);
        @NonNull Builder<T> get(@NonNull Function<@NonNull ZFuctone, @NonNull T> functionGet);
        @NonNull Builder<T> update(boolean update);
        @NonNull Builder<T> instance(@NonNull T instance);
        @NonNull LazyInstance<T> build();
    }
}