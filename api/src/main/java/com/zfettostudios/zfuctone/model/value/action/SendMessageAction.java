package com.zfettostudios.zfuctone.model.value.action;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class SendMessageAction implements Action {
    private boolean enable;
    private ValueString recipient;
    private boolean allPlayersIsRecipients;
    private boolean consoleIsRecipient;
    private ValueString message;
    private Destination destination;
    private Range range;

    @Override
    public @NonNull Type type() {
        return Type.SEND_MESSAGE;
    }
}