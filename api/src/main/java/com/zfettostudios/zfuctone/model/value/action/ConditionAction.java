package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.condition.Condition;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class ConditionAction implements Action {
    private boolean enable;
    private Condition condition;
    private On on;

    @Override
    public Type type() {
        return Type.CONDITION;
    }

    public static class ConditionActionBuilder {
        public @NonNull ConditionAction build() {
            if (condition == null) condition = Condition.empty();
            if (on == null) on = On.empty();

            return new ConditionAction(enable, condition, on);
        }
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @AllArgsConstructor
    public static class On {
        Actions trueActions;
        Actions falseActions;

        public static @NonNull On empty() {
            return new On(Actions.empty(), Actions.empty());
        }
    }
}
