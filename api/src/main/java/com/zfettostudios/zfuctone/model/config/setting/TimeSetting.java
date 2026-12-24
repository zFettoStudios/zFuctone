package com.zfettostudios.zfuctone.model.config.setting;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zjtime.TimeUnit;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(fluent = true)
public class TimeSetting {
    private long duration;
    private TimeUnit timeUnit;
}
