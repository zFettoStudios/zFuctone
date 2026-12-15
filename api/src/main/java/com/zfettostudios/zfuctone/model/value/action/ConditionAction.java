package com.zfettostudios.zfuctone.model.value.action;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class ConditionAction implements Action {
    private boolean enable;
    private String condition;
    private final On on;

    @Override
    public Type type() {
        return Type.CONDITION;
    }

    @Builder
    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    public static class On {
        private final Actions true_actions;
        private final Actions false_actions;
    }
}
