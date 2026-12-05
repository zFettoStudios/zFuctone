package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.event.Event;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class DisableEvent implements Event<DisableEvent> {
    private final @NonNull ZFuctone zfuctone;
    private boolean cancelled = false;
}
