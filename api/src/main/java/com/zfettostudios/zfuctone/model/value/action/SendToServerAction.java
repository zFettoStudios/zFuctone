package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class SendToServerAction implements Action {
    private boolean enable;
    private @NonNull String server;
    private @NonNull ValueString target;
    private boolean allPlayersIsTargets;

    @Override
    public @NonNull Type type() {
        return Type.SEND_TO_SERVER;
    }
}
