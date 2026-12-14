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
public class SudoMessageAction implements Action {
    private boolean enable;
    private ValueString sender;
    private boolean allPlayersIsSenders;
    private ValueString message;

    @Override
    public @NonNull Type type() {
        return Type.SUDO_MESSAGE;
    }
}
