package com.zfettostudios.zfuctone.module.integration;

import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface IntegrationHook<R> {
    static @NonNull IntegrationHook<?> empty() {
        return FactoryProvider.modelFactory().emptyIntegrationHook();
    }

    @NonNull R hook();
    @NonNull R unhook();
}
