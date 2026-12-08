package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class LifecycleCoreComponentAction implements Action {
    private boolean enable;
    private @NonNull Type type;
    private @NonNull ComponentType componentType;
    private @NonNull ValueString arguments;

    public enum ComponentType {
        ALL,
        FILE,
        ALL_FILES,
        COMMAND,
        MODULE,
    }
}
