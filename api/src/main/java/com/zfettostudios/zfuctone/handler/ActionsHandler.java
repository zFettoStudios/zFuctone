package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;

public interface ActionsHandler {
    @NonNull ActionsHandler handler(@NonNull PlatformPlayer sender, @NonNull Actions actions);
}