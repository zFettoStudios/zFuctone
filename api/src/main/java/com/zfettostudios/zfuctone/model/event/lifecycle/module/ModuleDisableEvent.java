package com.zfettostudios.zfuctone.model.event.lifecycle.module;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.module.Module;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class ModuleDisableEvent implements ModuleEvent<ModuleDisableEvent> {
    private final @NonNull Module<?> module;
    private final @NonNull Class<? extends Module<?>> moduleClass;
    private final @NonNull EventType type;
    private boolean cancelled = false;
}
