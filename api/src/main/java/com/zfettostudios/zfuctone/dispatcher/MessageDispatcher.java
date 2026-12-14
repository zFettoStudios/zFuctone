package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.model.context.MessageContext;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface MessageDispatcher {
    @NonNull MessageDispatcher dispatch(@NonNull MessageContext context);
}