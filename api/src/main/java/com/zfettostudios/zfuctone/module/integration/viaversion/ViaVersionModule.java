package com.zfettostudios.zfuctone.module.integration.viaversion;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public interface ViaVersionModule extends IntegrationModule {
    @Nullable String getVersion(@NonNull UUID uuid);
    @Nullable String getDisplayVersion(@NonNull
                                       PlatformUser player);
    int getProtocolVersion(@NonNull UUID uuid);

    @NonNull IntegrationConfig.ViaVersion config();
}
