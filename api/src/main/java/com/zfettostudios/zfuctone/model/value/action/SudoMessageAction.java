package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class SudoMessageAction implements Action {
    private boolean enable;
    private @NonNull ValueString sender;
    private boolean allPlayersIsSenders;
    private @NonNull ValueString message;

    @Override
    public @NonNull Type type() {
        return Type.SUDO_MESSAGE;
    }
}
