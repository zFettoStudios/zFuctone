package com.zfettostudios.zfuctone.module.integration.flectonepulse;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface FlectonePulseModule extends Module<FlectonePulseModule> {
    @NonNull IntegrationConfig.FlectonePulse config();

    @NonNull FlectonePulseModule disableModule(@NonNull Class<?> moduleClass);
    @NonNull FlectonePulseModule enableModule(@NonNull Class<?> moduleClass);
}
