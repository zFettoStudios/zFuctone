package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import com.zfettostudios.zfuctone.annotation.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.event.Event;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class DisableEvent implements Event<DisableEvent> {
    private final ZFuctone zfuctone;
    private boolean cancelled = false;
}
