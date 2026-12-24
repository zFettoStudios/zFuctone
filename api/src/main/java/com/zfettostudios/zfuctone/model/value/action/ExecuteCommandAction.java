package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class ExecuteCommandAction implements Action {
    private boolean enable;
    private Targets senders;
    private boolean asOperator;
    private ListOrString command;

    @Override
    public @NonNull Type type() {
        return Type.EXECUTE_COMMAND;
    }

    public static class ExecuteCommandActionBuilder {
        public @NonNull ExecuteCommandAction build() {
            if (senders == null) senders = Targets.empty();
            if (command == null) command = ListOrString.empty();

            return new ExecuteCommandAction(enable, senders, asOperator, command);
        }
    }
}
