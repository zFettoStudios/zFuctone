package com.zfettostudios.zfuctone.module.integration.geyser;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.UUID;

public interface GeyserModule extends IntegrationModule<GeyserModule> {
    int getProtocolVersion(@NonNull UUID uuid);

    @NonNull IntegrationConfig.Geyser config();
}
