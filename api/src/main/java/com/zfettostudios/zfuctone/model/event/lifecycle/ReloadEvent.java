package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import org.jspecify.annotations.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.event.Event;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class ReloadEvent implements Event<ReloadEvent> {
    private final @NonNull ZFuctone zfuctone;
    private final @NonNull EventType type;
    private boolean cancelled = false;
}
