package com.zfettostudios.zfuctone.model.value.action;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class CoreComponentAction implements Action {
    private boolean enable;
    private Type type;
    private LifecycleType lifecycleType;
    private ComponentType componentType;
    private ValueString arguments;

    public enum ComponentType {
        ALL,
        FILE,
        COMMAND,
        MODULE
    }

    public enum LifecycleType {
        RELOAD,
        ENABLE,
        DISABLE
    }
}
