package com.zfettostudios.zfuctone.module.integration;

import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface IntegrationModule<T> extends Module<T> {
    boolean isPluginExits();

    @NonNull String getName();
}
