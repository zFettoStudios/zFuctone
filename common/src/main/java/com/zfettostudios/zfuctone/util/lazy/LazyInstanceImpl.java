package com.zfettostudios.zfuctone.util.lazy;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

@RequiredArgsConstructor
public class LazyInstanceImpl<T> implements LazyInstance<T> {
    private final static Map<Class<?>, LazyInstance<?>> lazyInstances = new ConcurrentHashMap<>();

    private final Supplier<T> supplierGet;
    private final Function<ZFuctone, T> functionGet;
    private final boolean update;
    private final Class<T> type;
    private volatile int updateId = ZFuctoneProvider.updateId();
    private volatile T instance;

    @Override
    public @NonNull T get() {
        int latestUpdateId = ZFuctoneProvider.updateId();
        if (instance != null && (!update || updateId == latestUpdateId)) return instance;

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

    @RequiredArgsConstructor
    public static class BuilderImpl<T> implements Builder<T> {
        private final Class<T> type;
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
            LazyInstance<?> existing = lazyInstances.get(type);
            if (existing instanceof LazyInstanceImpl<?> impl && impl.type == type) return (LazyInstance<T>) impl;

            LazyInstanceImpl<T> lazyInstance = new LazyInstanceImpl<>(supplierGet, functionGet, update, type);
            if (instance != null) lazyInstance.instance = instance;

            lazyInstances.put(type, lazyInstance);

            return lazyInstance;
        }
    }
}
