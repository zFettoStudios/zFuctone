package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Targets;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class SendToServerAction implements Action {
    private boolean enable;
    private Targets targets;
    private String server;

    @Override
    public @NonNull Type type() {
        return Type.SEND_TO_SERVER;
    }

    public static class SendToServerActionBuilder {
        public @NonNull SendToServerAction build() {
            if (targets == null) targets = Targets.empty();
            if (server == null) server = "";

            return new SendToServerAction(enable, targets, server);
        }
    }
}
