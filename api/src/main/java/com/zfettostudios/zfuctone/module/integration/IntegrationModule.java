package com.zfettostudios.zfuctone.module.integration;

import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface IntegrationModule extends Module {
    boolean isPluginExits();

    @NonNull String getName();
}
