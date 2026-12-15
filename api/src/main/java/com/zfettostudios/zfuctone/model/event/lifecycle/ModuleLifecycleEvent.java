package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.constant.type.LifecycleType;
import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.module.Module;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class ModuleLifecycleEvent implements Event {
    private final Module<?> module;
    private final EventType type;
    private final LifecycleType lifecycleType;
    private boolean cancelled = false;
}
