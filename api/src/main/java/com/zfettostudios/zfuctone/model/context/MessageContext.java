package com.zfettostudios.zfuctone.model.context;

import lombok.Builder;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.util.GetMessage;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Builder
public record MessageContext(
    @NonNull PlatformUser sender,
    @NonNull GetMessage getMessage,
    @NonNull Destination destination,
    @NonNull Targets recipients
) {
    @Accessors(fluent = true)
    public static class MessageContextBuilder {
        public @NonNull MessageContext build() {
            requireNonNull(sender, "sender");

            if (getMessage == null) getMessage = GetMessage.ofLocalization(_ -> ListOrString.empty());
            if (destination == null) destination = Destination.empty();
            if (recipients == null) recipients = Targets.empty();

            return new MessageContext(sender, getMessage, destination, recipients);
        }
    }
}