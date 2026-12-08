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
public class PlayerQuitEvent implements PlayerEvent<PlayerQuitEvent> {
    private final @NonNull PlatformPlayer player;
    @Getter(value = AccessLevel.NONE)
    private final @NonNull Runnable removeQuitMessage;
    private boolean cancelled = false;

    public @NonNull PlayerQuitEvent removeQuitMessage() {
        removeQuitMessage.run();
        return this;
    }
}