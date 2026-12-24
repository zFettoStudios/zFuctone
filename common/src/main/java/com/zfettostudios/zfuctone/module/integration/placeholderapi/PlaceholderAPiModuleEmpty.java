package com.zfettostudios.zfuctone.module.integration.placeholderapi;

import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class PlaceholderAPiModuleEmpty extends PlaceholderAPIModuleImpl {
    @Override
    public @NonNull String setPlaceholders(@Nullable
                                           PlatformUser sender, @NonNull String input) {
        return requireNonNull(input, "input");
    }
}
