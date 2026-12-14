package com.zfettostudios.zfuctone.model.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@RequiredArgsConstructor
public class PlayerJoinEvent implements Event<PlayerJoinEvent> {
    private final PlatformPlayer player;
    @Getter(value = AccessLevel.NONE)
    private final @NonNull Runnable removeJoinMessage;
    private boolean cancelled = false;

    public @NonNull PlayerJoinEvent removeJoinMessage() {
        removeJoinMessage.run();
        return this;
    }
}