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
public class SudoMessageAction implements Action {
    private boolean enable;
    private Targets senders;
    private ListOrString message;

    @Override
    public @NonNull Type type() {
        return Type.SUDO_MESSAGE;
    }

    public static class SudoMessageActionBuilder {
        public @NonNull SudoMessageAction build() {
            if (senders == null) senders = Targets.empty();
            if (message == null) message = ListOrString.empty();

            return new SudoMessageAction(enable, senders, message);
        }
    }
}
