package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class SendMessageAction implements Action {
    private boolean enable;
    private @NonNull ValueString recipient;
    private boolean allPlayersIsRecipients;
    private boolean consoleIsRecipient;
    private @NonNull ValueString message;
    private @NonNull Destination destination;

    @Override
    public @NonNull Type type() {
        return Type.SEND_MESSAGE;
    }
}
