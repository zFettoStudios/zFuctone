package com.zfettostudios.zfuctone.model.event.message;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;

import java.util.Set;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class MessageSendEvent implements Event {
    private final Set<PlatformUser> receivers;
    private final Component message;
    private final Destination destination;
    private boolean cancelled = false;
}
