package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class ExecuteCoreAction implements Action {
    private boolean enable;

    @Override
    public @NonNull Type type() {
        return Type.EXECUTE_CORE;
    }
}
