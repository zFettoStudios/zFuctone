package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.model.context.MessageContext;
import org.jspecify.annotations.NonNull;

public interface MessageDispatcher {
    @NonNull MessageDispatcher dispatch(@NonNull MessageContext context);
}