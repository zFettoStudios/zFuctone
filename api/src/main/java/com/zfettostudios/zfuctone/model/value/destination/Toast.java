package com.zfettostudios.zfuctone.model.value.destination;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Toast implements Destination {
    private String icon;
    private Style style;

    @Override
    public @NonNull Type type() {
        return Type.TOAST;
    }

    public static class ToastBuilder {
        public @NonNull Toast build() {
            if (icon == null) icon = "";
            if (style == null) style = Style.GOAL;

            return new Toast(icon, style);
        }
    }

    public enum Style {
        TASK,
        GOAL,
        CHALLENGE
    }
}
