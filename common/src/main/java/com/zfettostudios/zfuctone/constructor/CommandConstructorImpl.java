package com.zfettostudios.zfuctone.constructor;

import lombok.Getter;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.constructor.listener.CommandConstructorListener;
import com.zfettostudios.zfuctone.handler.ActionsHandler;
import com.zfettostudios.zfuctone.model.constant.context.ContextKey;
import com.zfettostudios.zfuctone.model.constant.context.ContextType;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.platform.cloud.parser.PlayerParser;
import com.zfettostudios.zfuctone.platform.cloud.parser.WorldParser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.util.Utils;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.standard.BooleanParser;
import org.incendo.cloud.parser.standard.DoubleParser;
import org.incendo.cloud.parser.standard.FloatParser;
import org.incendo.cloud.parser.standard.IntegerParser;
import org.incendo.cloud.parser.standard.LongParser;
import org.incendo.cloud.parser.standard.StringParser;
import org.incendo.cloud.parser.standard.UUIDParser;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class CommandConstructorImpl implements CommandConstructor {
    private final LazyInstance<CommandRegistry> commandRegistry = LazyInstance.build(CommandRegistry.class,
        ZFuctone::commandRegistry);
    private final LazyInstance<PermissionRegistry> permissionRegistry = LazyInstance.build(PermissionRegistry.class,
        ZFuctone::permissionRegistry);
    private final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.build(ListenerRegistry.class,
        ZFuctone::listenerRegistry);
    private final LazyInstance<ActionsHandler> actionsHandler = LazyInstance.build(ActionsHandler.class,
        ZFuctone::actionsHandler);
    private final Map<String, CommandValue> commands = ZFuctoneProvider.get().fileFacade().commands();

    private final CommandConstructorListener listener = new CommandConstructorListener(this);
    @Getter
    private final List<List<String>> notDisplayInTabAliases = new CopyOnWriteArrayList<>();

    @Override
    public @NonNull CommandConstructor register(@NonNull CommandValue command) {
        requireNonNull(command, "command");

        register(command, Collections.newSetFromMap(new IdentityHashMap<>()));
        return this;
    }

    private void register(@NonNull CommandValue command, @NonNull Set<CommandValue> seen) {
        requireNonNull(command, "command");
        requireNonNull(seen, "seen");

        if (!seen.add(command)) return;

        if (command.enable()) {
            List<String> aliases = command.aliases() != null ? command.aliases().asList() : null;
            if (aliases != null && !aliases.isEmpty()) registerCommand(command, aliases);
        }

        if (command.values() != null) {
            command.values().parallelStream().forEach(child -> {
                if (child != null) register(child, seen);
            });
        }
    }

    private void registerCommand(CommandValue command, List<String> aliases) {
        String name = aliases.getFirst();
        String[] tail = Utils.tailAfter(aliases, 0);

        boolean hasDescription = command.description() != null && !command.description().isEmpty();

        if (!command.displayInTab()) notDisplayInTabAliases.add(aliases);

        commandRegistry.get().register(CommandConstructor.class, manager -> {
            Command.Builder<PlatformUser> builder = hasDescription
                ? manager.commandBuilder(name, Description.description(command.description().asString()), tail)
                : manager.commandBuilder(name, tail);

            registerSubCommands(manager, builder, command, command.subCommands());

            return commonHandler(builder, command);
        });
    }

    private Command.Builder<PlatformUser> commonHandler(Command.Builder<PlatformUser> builder,
                                                        CommandValue command) {
        return builder.handler(context -> {
            PlatformUser sender = context.sender();

            FormattingContext formattingContext = FormattingContext.empty();

            formattingContext.setType(ContextType.COMMAND);
            formattingContext.setSender(sender);
            formattingContext.set(ContextKey.COMMAND_VALUE, command);
            formattingContext.set(ContextKey.COMMAND_CONTEXT, context);

            boolean isPermissionAbsent = command.permission() != null && command.permission().name() != null
                && !command.permission().name().isEmpty() && !command.permission().enable()
                && !sender.hasPermission(command.permission().name());

            if (isPermissionAbsent) {
                if (command.permission().actionsInAbsence() != null)
                    actionsHandler.get().process(command.permission().actionsInAbsence(), formattingContext);

                return;
            }

            if (command.actions() != null) actionsHandler.get().process(command.actions(), formattingContext);
        });
    }

    @Override
    public @NonNull CommandConstructor unregister(@NonNull String name) {
        requireNonNull(name, "name");

        commandRegistry.get().unregister(CommandConstructor.class, name);
        notDisplayInTabAliases.removeIf(aliases -> aliases.stream().anyMatch(name::equalsIgnoreCase));

        return this;
    }

    private void registerSubCommands(CommandManager<PlatformUser> manager, Command.Builder<PlatformUser> parent,
                                     CommandValue command, SubCommands subs) {
        if (subs == null || !subs.enable()) return;

        for (SubCommand sub : subs.values()) {
            if (sub == null || !sub.enable()) continue;

            List<String> aliases = sub.aliases() != null ? sub.aliases().asList() : null;
            if (aliases == null || aliases.isEmpty()) continue;

            String name = aliases.getFirst();
            String[] tail = Utils.tailAfter(aliases, 0);

            Command.Builder<PlatformUser> builder;

            if (sub.isInput()) builder = applyArgument(parent, sub);
            else {
                builder = sub.description() != null && !sub.description().isEmpty()
                    ? parent.literal(name, Description.description(sub.description().asString()), tail)
                    : parent.literal(name, tail);
            }

            if (builder == null) continue;

            manager.command(commonHandler(builder, command).build());

            registerSubCommands(manager, builder, command, sub.subCommands());
        }
    }

    private Command.Builder<PlatformUser> applyArgument(Command.Builder<PlatformUser> builder, SubCommand subCommand) {
        SubCommand.InputType type = subCommand.inputType() != null ? subCommand.inputType() :
            SubCommand.InputType.STRING;

        String name = subCommand.aliases() != null ? subCommand.aliases().asList().getFirst() : null;
        if (name == null) return null;

        return switch (type) {
            case STRING -> builder.required(name, StringParser.stringParser());
            case WORLD -> builder.required(name, WorldParser.worldParser());
            case PLAYER -> builder.required(name, PlayerParser.playerParser());
            case STRING_LINE -> builder.required(name, StringParser.greedyStringParser());
            case DOUBLE -> applyNumber(builder, subCommand.range(), Double.class, name);
            case INTEGER -> applyNumber(builder, subCommand.range(), Integer.class, name);
            case LONG -> applyNumber(builder, subCommand.range(), Long.class, name);
            case FLOAT -> applyNumber(builder, subCommand.range(), Float.class, name);
            case BOOLEAN -> builder.required(name, BooleanParser.booleanParser());
            case UUID -> builder.required(name, UUIDParser.uuidParser());
        };
    }

    private <T extends Number> Command.Builder<PlatformUser> applyNumber(Command.Builder<PlatformUser> builder,
                                                                         SubCommand.Range range, Class<T> numberClass, String name) {
        boolean useRange = range != null && range.enable();
        Number min = useRange ? range.min() : null;
        Number max = useRange ? range.max() : null;

        ParserDescriptor<PlatformUser, ?> parser = switch (numberClass) {
            case Class<?> c when c == Double.class -> useRange
                ? DoubleParser.doubleParser(
                    min != null ? min.doubleValue() : Double.MIN_VALUE,
                    max != null ? max.doubleValue() : Double.MAX_VALUE
                ) : DoubleParser.doubleParser();
            case Class<?> c when c == Integer.class -> useRange
                ? IntegerParser.integerParser(
                    min != null ? min.intValue() : Integer.MIN_VALUE,
                    max != null ? max.intValue() : Integer.MAX_VALUE
                ) : IntegerParser.integerParser();
            case Class<?> c when c == Long.class -> useRange
                ? LongParser.longParser(
                    min != null ? min.longValue() : Long.MIN_VALUE,
                    max != null ? max.longValue() : Long.MAX_VALUE
                ) : LongParser.longParser();
            case Class<?> c when c == Float.class -> useRange
                ? FloatParser.floatParser(
                    min != null ? min.floatValue() : Float.MIN_VALUE,
                    max != null ? max.floatValue() : Float.MAX_VALUE
                ) : FloatParser.floatParser();
            default -> null;
        };

        if (parser == null) return null;

        return builder.required(name, parser);
    }

    @Override
    public @NonNull CommandConstructor reload() {
        commonDisable();

        commands.values().parallelStream().forEach(this::register);
        return this;
    }

    @Override
    public @NonNull CommandConstructor enable() {
        listenerRegistry.get().register(CommandConstructor.class, listener);

        commands.values().parallelStream().forEach(this::register);

        return this;
    }

    @Override
    public @NonNull CommandConstructor disable() {
        commonDisable();

        listenerRegistry.get().unregisterAll(CommandConstructor.class);
        return this;
    }

    private void commonDisable() {
        commandRegistry.get().unregisterAll(CommandConstructor.class);
        permissionRegistry.get().unregisterAll(CommandConstructor.class);
        notDisplayInTabAliases.clear();
    }
}
