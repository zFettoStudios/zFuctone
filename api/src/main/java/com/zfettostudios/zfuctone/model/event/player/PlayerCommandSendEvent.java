package com.zfettostudios.zfuctone.model.event.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Collection;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class PlayerCommandSendEvent implements Event<PlayerCommandSendEvent> {
    private final PlatformPlayer player;
    private final Collection<String> commands;
    private boolean cancelled = false;
}