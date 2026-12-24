package com.zfettostudios.zfuctone.model.config.setting;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.ValueString;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@NoArgsConstructor
@Accessors(fluent = true)
public class PlaceholderValueSetting implements EnableSetting {
    private boolean enable;
    private ValueString value;

    public PlaceholderValueSetting(@NonNull
                                   ValueString value) {
        requireNonNull(value, "value");

        this.enable = true;
        this.value = value;
    }
}