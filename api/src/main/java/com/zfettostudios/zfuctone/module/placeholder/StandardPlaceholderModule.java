package com.zfettostudios.zfuctone.module.placeholder;

import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface StandardPlaceholderModule {
    @NonNull PlaceholderConfig.Standard config();
}
