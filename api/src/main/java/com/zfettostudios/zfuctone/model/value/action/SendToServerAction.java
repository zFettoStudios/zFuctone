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
public class SendToServerAction implements Action {
    private boolean enable;
    private String server;
    private ValueString target;
    private boolean allPlayersIsTargets;

    @Override
    public @NonNull Type type() {
        return Type.SEND_TO_SERVER;
    }
}
