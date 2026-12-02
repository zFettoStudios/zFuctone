package com.zfettostudios.zfuctone.model.event.lifecycle;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.event.Event;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class EnableEvent implements Event<EnableEvent> {
    private final @NonNull ZFuctone zfuctone;
    private boolean cancelled = false;
}
