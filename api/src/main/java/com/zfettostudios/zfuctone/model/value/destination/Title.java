package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Title implements Destination {
    private ListOrString subtitle;
    private Times times;

    @Override
    public @NonNull Type type() {
        return Type.TITLE;
    }

    public static class TitleBuilder {
        public @NonNull Title build() {
            if (subtitle == null) subtitle = ListOrString.empty();
            if (times == null) times = new Times();

            return new Title(subtitle, times);
        }
    }
}
