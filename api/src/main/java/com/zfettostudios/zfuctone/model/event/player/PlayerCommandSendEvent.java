package com.zfettostudios.zfuctone.model.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.function.Consumer;

@Getter
@Setter
@Accessors(fluent = true)
@RequiredArgsConstructor
public class PlayerCommandSendEvent implements PlayerEvent<PlayerCommandSendEvent> {
    private final @NonNull PlatformPlayer player;
    @Getter(value = AccessLevel.NONE)
    private final @NonNull Consumer<String> removeCommand;
    private boolean cancelled = false;

    public @NonNull PlayerCommandSendEvent removeCommand(@NonNull String command) {
        removeCommand.accept(command);
        return this;
    }

    public @NonNull PlayerCommandSendEvent removeCommands(@NonNull Collection<String> commands) {
        for (String command : commands) removeCommand.accept(command);
        return this;
    }
}