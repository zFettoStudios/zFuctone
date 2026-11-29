package com.zfettostudios.zfuctone.util;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public interface LazyInstance<T> {
    @NonNull T get();

    static @NonNull <I> LazyInstance<I> build(@NonNull Supplier<@NonNull I> supplier) {
        return FactoryProvider.utilFactory().buildLazyInstance(supplier);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Function<@NonNull ZFuctone, @NonNull I> function) {
        return FactoryProvider.utilFactory().buildLazyInstance(function);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Supplier<@NonNull I> supplier, boolean update) {
        return FactoryProvider.utilFactory().buildLazyInstance(supplier, update);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Function<@NonNull ZFuctone, @NonNull I> function, boolean update) {
        return FactoryProvider.utilFactory().buildLazyInstance(function, update);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Supplier<@NonNull I> supplier, @Nullable I init) {
        return FactoryProvider.utilFactory().buildLazyInstance(supplier, init);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Function<@NonNull ZFuctone, @NonNull I> function, @Nullable I init) {
        return FactoryProvider.utilFactory().buildLazyInstance(function, init);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Supplier<@NonNull I> supplier, boolean update, @Nullable I init) {
        return FactoryProvider.utilFactory().buildLazyInstance(supplier, update, init);
    }

    static @NonNull <I> LazyInstance<I> build(@NonNull Function<@NonNull ZFuctone, @NonNull I> function, boolean update,
                                              @Nullable I init) {
        return FactoryProvider.utilFactory().buildLazyInstance(function, update, init);
    }
}
