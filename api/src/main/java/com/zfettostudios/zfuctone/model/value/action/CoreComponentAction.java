package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class CoreComponentAction implements Action {
    private boolean enable;
    private @NonNull Type type;
    private @NonNull LifecycleType lifecycleType;
    private @NonNull ComponentType componentType;
    private @NonNull ValueString arguments;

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
