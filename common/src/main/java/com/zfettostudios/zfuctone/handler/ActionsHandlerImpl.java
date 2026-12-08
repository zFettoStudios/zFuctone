package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;
import com.zfettostudios.zfuctone.model.value.action.Action;

public class ActionsHandlerImpl implements ActionsHandler {
    @Override
    public @NonNull ActionsHandler handler(@NonNull PlatformPlayer sender, @NonNull Actions actions) {
        if (!actions.enable()) return this;

        for (Action action : actions.values()) handler(sender, action);

        return this;
    }

    private void handler(@NonNull PlatformPlayer sender, @NonNull Action action) {

    }
}