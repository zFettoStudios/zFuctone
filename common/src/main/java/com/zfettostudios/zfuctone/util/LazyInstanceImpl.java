package com.zfettostudios.zfuctone.util;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class LazyInstanceImpl<T> implements LazyInstance<T> {
    private final Supplier<T> supplierGet;
    private final Function<ZFuctone, T> functionGet;
    private final boolean update;
    private volatile int updateId = ZFuctoneProvider.updateId();
    private volatile T instance;

    @Override
    public @NonNull T get() {
        int latestUpdateId = ZFuctoneProvider.updateId();
        T current = instance;
        if (current != null && (!update || updateId == latestUpdateId)) return current;

        synchronized (this) {
            latestUpdateId = ZFuctoneProvider.updateId();
            if (instance == null || (update && updateId != latestUpdateId)) {
                if (supplierGet != null) instance = supplierGet.get();
                else if (functionGet != null) instance = functionGet.apply(ZFuctoneProvider.get());
                else throw new IllegalStateException("Cannot resolve instance: both supplierGet and functionGet are null");

                updateId = latestUpdateId;
            }

            return instance;
        }
    }

    public static class BuilderImpl<T> implements Builder<T> {
        private Supplier<T> supplierGet;
        private Function<ZFuctone, T> functionGet;
        private boolean update = true;
        private T instance;

        @Override
        public @NonNull Builder<T> get(@NonNull Supplier<T> supplierGet) {
            this.supplierGet = supplierGet;
            return this;
        }

        @Override
        public @NonNull Builder<T> get(@NonNull Function<@NonNull ZFuctone, T> functionGet) {
            this.functionGet = functionGet;
            return this;
        }

        @Override
        public @NonNull Builder<T> update(boolean update) {
            this.update = update;
            return this;
        }

        @Override
        public @NonNull Builder<T> instance(@NonNull T instance) {
            this.instance = instance;
            return this;
        }

        @Override
        public @NonNull LazyInstance<T> build() {
            LazyInstanceImpl<T> lazyInstance = new LazyInstanceImpl<>(supplierGet, functionGet, update);

            lazyInstance.instance = instance;

            return lazyInstance;
        }
    }
}
