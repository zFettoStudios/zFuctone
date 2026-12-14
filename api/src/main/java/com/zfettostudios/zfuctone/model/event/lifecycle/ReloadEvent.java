package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import com.zfettostudios.zfuctone.annotation.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.event.Event;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class ReloadEvent implements Event<ReloadEvent> {
    private final ZFuctone zfuctone;
    private final EventType type;
    private boolean cancelled = false;
}
