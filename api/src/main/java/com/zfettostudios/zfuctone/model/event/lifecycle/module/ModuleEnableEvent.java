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
public class ModuleEnableEvent implements ModuleEvent<ModuleEnableEvent> {
    private @NonNull final Module<?> module;
    private @NonNull final Class<? extends Module<?>> moduleClass;
    private @NonNull final EventType type;
    private boolean cancelled = false;
}
