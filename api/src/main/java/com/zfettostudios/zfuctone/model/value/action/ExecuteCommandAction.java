package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class ExecuteCommandAction implements Action {
    private boolean enable;
    private @NonNull ValueString sender;
    private boolean allPlayersIsSenders;
    private boolean consoleIsSender;
    private boolean asOperator;
    private @NonNull ValueString command;

    @Override
    public @NonNull Type type() {
        return Type.EXECUTE_COMMAND;
    }
}
