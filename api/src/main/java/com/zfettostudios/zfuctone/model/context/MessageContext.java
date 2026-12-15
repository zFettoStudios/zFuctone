package com.zfettostudios.zfuctone.model.context;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.constant.EmptyArraysConstant;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.util.GetMessage;
import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.DestinationImpl;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public record MessageContext(
    @NonNull PlatformPlayer sender,
    @NonNull GetMessage getMessage,
    @NonNull Destination destination,
    @NonNull Range range,
    boolean everyone,
    boolean consoleIsRecipient,
    @NonNull PlatformPlayer[] recipients
) {
    public static @NonNull Builder builder() {
        return new Builder();
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    public static class Builder {
        private PlatformPlayer sender;
        private GetMessage getMessage;
        private Destination destination;
        private Range range;
        private boolean everyone = false;
        private boolean consoleIsRecipient = false;
        private PlatformPlayer[] recipients;

        public @NonNull Builder recipients(@NonNull PlatformPlayer... recipients) {
            requireNonNull(recipients, "recipients");

            this.recipients = recipients;
            return this;
        }

        public @NonNull MessageContext build() {
            requireNonNull(sender, "sender");

            if (getMessage == null) getMessage = GetMessage.ofLocalization(_ -> ValueString.build());
            if (destination == null) destination = new DestinationImpl();
            if (range == null) range = new Range();
            if (recipients == null) recipients = EmptyArraysConstant.PLAYER;

            return new MessageContext(sender, getMessage, destination, range,
                everyone, consoleIsRecipient, recipients);
        }
    }
}