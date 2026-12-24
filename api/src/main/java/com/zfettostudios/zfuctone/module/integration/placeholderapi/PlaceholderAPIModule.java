package com.zfettostudios.zfuctone.module.integration.placeholderapi;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

public interface PlaceholderAPIModule extends IntegrationModule {
    @NonNull String setPlaceholders(@Nullable
                                    PlatformUser sender, @NonNull String string);

    @NonNull IntegrationConfig.PlaceholderAPI config();
}
