package com.zfettostudios.zfuctone.module.integration;

import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface IntegrationHook {
    static @NonNull IntegrationHook empty() {
        return FactoryProvider.modelFactory().emptyIntegrationHook();
    }

    @NonNull IntegrationHook hook();
    @NonNull IntegrationHook unhook();
}
