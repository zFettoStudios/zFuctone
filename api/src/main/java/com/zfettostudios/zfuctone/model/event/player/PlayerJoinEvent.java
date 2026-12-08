package com.zfettostudios.zfuctone.model.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class PlayerJoinEvent implements PlayerEvent<PlayerJoinEvent> {
    private final @NonNull PlatformPlayer player;
    @Getter(value = AccessLevel.NONE)
    private final @NonNull Runnable removeJoinMessage;
    private boolean cancelled = false;

    public @NonNull PlayerJoinEvent removeJoinMessage() {
        removeJoinMessage.run();
        return this;
    }
}