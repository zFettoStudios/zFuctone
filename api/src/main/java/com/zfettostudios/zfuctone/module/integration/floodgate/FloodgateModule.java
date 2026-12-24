package com.zfettostudios.zfuctone.module.integration.floodgate;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public interface FloodgateModule extends IntegrationModule {
    @NonNull PlayerEdition getEdition(@NonNull UUID uuid);
    @Nullable String getDisplayEdition(@NonNull
                                       PlatformUser player);
    @Nullable String getVersion(@NonNull UUID uuid);
    @Nullable String getDisplayVersion(@NonNull
                                       PlatformUser player);

    @NonNull IntegrationConfig.Floodgate config();
}
