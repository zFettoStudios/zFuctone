package com.zfettostudios.zfuctone.module.integration.miniplaceholders;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModule;
import com.zfettostudios.zfuctone.annotation.NonNull;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public interface MiniPlaceholdersModule extends IntegrationModule {
    @NonNull TagResolver getPlaceholders();

    @NonNull IntegrationConfig.MiniPlaceholders config();
}