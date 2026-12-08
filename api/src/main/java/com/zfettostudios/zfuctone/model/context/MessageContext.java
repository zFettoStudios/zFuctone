package com.zfettostudios.zfuctone.model.context;

import lombok.Builder;

import com.zfettostudios.zfuctone.dispatcher.GetMessage;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;

@Builder
public record MessageContext(
    @NonNull PlatformPlayer sender,
    @NonNull GetMessage getMessage,
    @NonNull Destination destination,
    boolean everyone,
    boolean consoleIsRecipient,
    @NonNull PlatformPlayer... recipients
) {
}