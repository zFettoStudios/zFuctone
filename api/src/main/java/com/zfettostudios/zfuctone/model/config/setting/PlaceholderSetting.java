package com.zfettostudios.zfuctone.model.config.setting;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@NoArgsConstructor
@Accessors(fluent = true)
public class PlaceholderSetting implements EnableSetting {
    private boolean enable;
    private String name;

    public PlaceholderSetting(@NonNull String name) {
        requireNonNull(name, "name");

        this.enable = true;
        this.name = name;
    }
}
