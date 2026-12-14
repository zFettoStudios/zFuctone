package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ActionsHandler {
    @NonNull ActionsHandler process(@NonNull Actions actions, @NonNull FormattingContext context);
}