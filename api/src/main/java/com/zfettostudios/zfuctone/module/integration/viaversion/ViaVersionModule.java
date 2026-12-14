package com.zfettostudios.zfuctone.module.integration.viaversion;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public interface ViaVersionModule extends IntegrationModule<ViaVersionModule> {
    @Nullable String getVersion(@NonNull UUID uuid);
    @Nullable String getDisplayVersion(@NonNull PlatformPlayer player);
    int getProtocolVersion(@NonNull UUID uuid);

    @NonNull IntegrationConfig.ViaVersion config();
}
