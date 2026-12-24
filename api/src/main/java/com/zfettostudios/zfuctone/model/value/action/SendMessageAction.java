package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class SendMessageAction implements Action {
    private boolean enable;
    private Targets recipients;
    private ListOrString message;
    private Destination destination;

    @Override
    public @NonNull Type type() {
        return Type.SEND_MESSAGE;
    }

    public static class SendMessageActionBuilder {
        public @NonNull SendMessageAction build() {
            if (recipients == null) recipients = Targets.empty();
            if (message == null) message = ListOrString.empty();
            if (destination == null) destination = Destination.empty();

            return new SendMessageAction(enable, recipients, message, destination);
        }
    }
}
