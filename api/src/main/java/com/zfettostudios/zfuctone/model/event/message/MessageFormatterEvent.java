package com.zfettostudios.zfuctone.model.event.message;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.event.Event;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class MessageFormatterEvent implements Event<MessageFormatterEvent> {
    private final EventType type;
    private final FormattingContext context;
    private boolean cancelled = false;
}