package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public interface CommandRegistry {
    @NonNull CommandRegistry register(@NonNull Class<?> moduleClass, @NonNull Function<@NonNull CommandManager<PlatformPlayer>,
        Command.@NonNull Builder<PlatformPlayer>> builder);

    @NonNull CommandRegistry unregister(@NonNull Class<?> moduleClass, @NonNull String commandName);
    @NonNull CommandRegistry unregister(@NonNull String commandName);

    @NonNull CommandRegistry unregisterAll(@NonNull Class<?> moduleClass);
    @NonNull CommandRegistry unregisterAll();

    @Nullable Set<String> getCommands(@NonNull Class<?> moduleClass);
    @NonNull Map<Class<?>, Set<String>> getCommands();
    @NonNull CommandManager<PlatformPlayer> getCommandManager();
}