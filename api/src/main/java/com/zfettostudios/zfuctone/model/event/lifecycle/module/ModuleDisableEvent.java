package com.zfettostudios.zfuctone.model.event.lifecycle.module;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class ModuleDisableEvent implements Event<ModuleDisableEvent> {
    private final Module<?> module;
    private final Class<? extends Module<?>> moduleClass;
    private final EventType type;
    private boolean cancelled = false;
}
