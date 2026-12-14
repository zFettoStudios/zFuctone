package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class SubCommands {
    private boolean enable;
    private final List<SubCommand> values = new CopyOnWriteArrayList<>();
}
