package com.zfettostudios.zfuctone.constructor;

import lombok.Getter;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.constructor.listener.CommandConstructorListener;
import com.zfettostudios.zfuctone.handler.ActionsHandler;
import com.zfettostudios.zfuctone.model.constant.command.CommandArgumentName;
import com.zfettostudios.zfuctone.model.value.command.Command;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.parser.standard.StringParser;
import org.incendo.cloud.permission.Permission;
import org.incendo.cloud.permission.PermissionResult;
import org.incendo.cloud.suggestion.SuggestionProvider;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CommandConstructorImpl implements CommandConstructor {
    private final LazyInstance<CommandRegistry> commandRegistry = LazyInstance.builder(CommandRegistry.class)
        .get(ZFuctone::commandRegistry)
        .build();
    private final LazyInstance<PermissionRegistry> permissionRegistry = LazyInstance.builder(PermissionRegistry.class)
        .get(ZFuctone::permissionRegistry)
        .build();
    private final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.builder(ListenerRegistry.class)
        .get(ZFuctone::listenerRegistry)
        .build();
    private final LazyInstance<ActionsHandler> actionsHandler = LazyInstance.builder(ActionsHandler.class)
        .get(ZFuctone::actionsHandler)
        .build();

    private final CommandConstructorListener listener = new CommandConstructorListener(this);
    @Getter
    private final List<List<String>> notDisplayInTabAliases = new CopyOnWriteArrayList<>();

    @Override
    public @NonNull CommandConstructor register(@NonNull Command command) {
        if (command.values() != null && !command.values().isEmpty()) {
            for (Command receivedCommand : command.values()) {
                if (!command.aliases().asList().getFirst().equalsIgnoreCase(receivedCommand.aliases().asList().getFirst()))
                    register(receivedCommand);
            }

            return this;
        }

        commandRegistry.get().register(CommandConstructor.class, manager -> {
            org.incendo.cloud.Command.Builder<PlatformPlayer> builder;

            List<String> aliases = new ArrayList<>(command.aliases().asList());
            aliases.removeFirst();

            if (command.description() != null && !command.description().isEmpty()) {
                builder = manager.commandBuilder(command.aliases().asList().getFirst(),
                    Description.description(command.description()), aliases.toArray(new String[0]));
            }
            else builder = manager.commandBuilder(command.aliases().asList().getFirst(), aliases.toArray(new String[0]));

            registerSubCommands(manager, command, builder);

            if (command.permission().enable()) builder.permission(command.permission().name());
            if (command.displayInTab()) notDisplayInTabAliases.add(aliases);

            builder.handler(context ->
                actionsHandler.get().handler(context.sender(), command.actions()));

            return builder;
        });

        return this;
    }

    private void registerSubCommands(CommandManager<PlatformPlayer> manager, Command command,
                                     org.incendo.cloud.Command.Builder<PlatformPlayer> builder) {

    }

    private void registerCommand(CommandManager<PlatformPlayer> manager,
                                 org.incendo.cloud.Command.Builder<PlatformPlayer> builder) {
        Permission permission = builder.commandPermission();

        manager.command(builder.permission(player ->
                PermissionResult.of(player.hasPermission(permission.permissionString()), permission)).build());
    }

    @Override
    public @NonNull CommandConstructor reload() {
        commandRegistry.get().unregisterAll(CommandConstructor.class);
        permissionRegistry.get().unregisterAll(CommandConstructor.class);
        return this;
    }

    @Override
    public @NonNull CommandConstructor enable() {
        listenerRegistry.get().register(CommandConstructor.class, listener);
        return this;
    }

    @Override
    public @NonNull CommandConstructor disable() {
        commandRegistry.get().unregisterAll(CommandConstructor.class);
        permissionRegistry.get().unregisterAll(CommandConstructor.class);
        listenerRegistry.get().unregisterAll(CommandConstructor.class);
        return this;
    }
}