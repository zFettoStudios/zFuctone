package com.zfettostudios.zfuctone.module.placeholder;

import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface CustomPlaceholderModule extends Module<CustomPlaceholderModule> {
    @NonNull PlaceholderConfig config();
}