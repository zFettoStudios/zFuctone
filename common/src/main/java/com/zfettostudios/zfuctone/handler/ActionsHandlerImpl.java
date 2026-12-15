package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.exception.ReloadException;
import com.zfettostudios.zfuctone.formatting.TextFormatter;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.platform.console.Console;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.action.ExecuteCommandAction;
import com.zfettostudios.zfuctone.model.value.action.CoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.PermissionAction;
import com.zfettostudios.zfuctone.model.value.action.PlaySoundAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.action.SendToServerAction;
import com.zfettostudios.zfuctone.model.value.action.SudoMessageAction;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.model.value.action.Action;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ActionsHandlerImpl implements ActionsHandler {
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(PlatformPlayerService.class,
        ZFuctone::playerService);
    private final LazyInstance<Console> console = LazyInstance.build(Console.class,
        ZFuctone::console);
    private final LazyInstance<TextFormatter> textFormatter = LazyInstance.build(TextFormatter.class,
        ZFuctone::textFormatter);

    @Override
    public ActionsHandler process(Actions actions, FormattingContext context) {
        requireNonNull(actions);
        requireNonNull(context);

        PlatformPlayer sender = context.getSender();
        if (sender == null || !actions.enable()) return this;

        for (Action action : actions.values()) {
            if (!action.enable()) continue;

            switch (action.type()) {
                case SEND_MESSAGE -> {
                    if (action instanceof SendMessageAction sendMessageAction)
                        sendMessage(sender, sendMessageAction);
                }
                case PLAY_SOUND -> {
                    if (action instanceof PlaySoundAction playSoundAction) playSound(playSoundAction);
                }
                case EXECUTE_COMMAND ->  {
                    if (action instanceof ExecuteCommandAction executeCommandAction)
                        executeCommand(executeCommandAction);
                }
                case GIVE_PERMISSION, TAKE_PERMISSION -> {
                    if (action instanceof PermissionAction permissionAction)
                        permissionAction(permissionAction);
                }
                case SUDO_MESSAGE -> {
                    if (action instanceof SudoMessageAction sudoMessageAction)
                        sudoMessage(sender, sudoMessageAction);
                }
                case SEND_TO_SERVER -> {
                    if (action instanceof SendToServerAction sendToServerAction)
                        sendToServer(sendToServerAction);
                }
                case CORE_COMPONENT -> {
                    if (action instanceof CoreComponentAction lifecycleCoreComponentAction)
                        lifecycleCoreComponent(lifecycleCoreComponentAction);
                }
            }
        }

        return this;
    }

    private void lifecycleCoreComponent(CoreComponentAction action) {
        if (action.lifecycleType() == null) return;

        ZFuctone zfuctone = ZFuctoneProvider.get();
        CoreComponentAction.ComponentType componentType = action.componentType() != null
            ? action.componentType()
            : CoreComponentAction.ComponentType.ALL;

        try {
            switch (action.lifecycleType()) {
                case RELOAD -> {
                    switch (componentType) {
                        case ALL -> zfuctone.reload();
                        case FILE -> zfuctone.fileFacade().reload();
                        case COMMAND -> {
                            zfuctone.commandConstructor().reload();
                            zfuctone.fileFacade().commands().values()
                                .forEach(command -> zfuctone.commandConstructor().register(command));
                        }
                        case MODULE -> zfuctone.moduleController().reload();
                    }
                }
                case ENABLE -> {
                    switch (componentType) {
                        case ALL -> zfuctone.enable();
                        case FILE -> zfuctone.fileFacade().enable();
                        case COMMAND -> {
                            zfuctone.commandConstructor().enable();
                            zfuctone.fileFacade().commands().values()
                                .forEach(command -> zfuctone.commandConstructor().register(command));
                        }
                        case MODULE -> zfuctone.moduleController().enable();
                    }
                }
                case DISABLE -> {
                    switch (componentType) {
                        case ALL -> zfuctone.disable();
                        case FILE -> zfuctone.fileFacade().disable();
                        case COMMAND -> zfuctone.commandConstructor().disable();
                        case MODULE -> zfuctone.moduleController().disable();
                    }
                }
            }
        } catch (ReloadException e) {
            console.get().warn("Reload failed: {}", e.getMessage());
        }
    }

    private void sendToServer(SendToServerAction action) {
        List<PlatformPlayer> targets = collectRecipients(action.allPlayersIsTargets(),
            false, action.target());
    }

    private void sudoMessage(PlatformPlayer sender, SudoMessageAction action) {
        List<PlatformPlayer> senders = collectRecipients(action.allPlayersIsSenders(),
            false, action.sender());

        for (PlatformPlayer player : senders) {
            FormattingContext formattingContext = FormattingContext.build();

            formattingContext.setSender(sender);
            formattingContext.setRecipient(player);
            formattingContext.setRawText(action.message());

            player.sudoMessage(textFormatter.get().formatting(formattingContext));
        }
    }

    private void permissionAction(PermissionAction action) {
        List<PlatformPlayer> targets = collectRecipients(action.allPlayersIsTargets(),
            false, action.target());

        for (PlatformPlayer target : targets) {
            if (action.type() == Action.Type.GIVE_PERMISSION) target.givePermission(ValueString.build(action.permission()));
            else target.takePermission(ValueString.build(action.permission()));
        }
    }

    private void sendMessage(PlatformPlayer sender, SendMessageAction action) {
        List<PlatformPlayer> recipients = collectRecipients(action.allPlayersIsRecipients(),
            action.consoleIsRecipient(), action.recipient());

        Destination destination = action.destination();

        for (PlatformPlayer recipient : recipients) {
            Component component = textFormatter.get().formatting(sender, recipient, action.message());

            switch (destination.type()) {
                case ACTION_BAR -> {
                    if (destination instanceof ActionBar actionBar)
                        recipient.sendActionBar(component, actionBar.times().stay());
                }
                case BOSS_BAR -> {
                    if (destination instanceof BossBar bossBar) recipient.sendBossBar(component, bossBar);
                }
                case CHAT -> recipient.sendMessage(component);
                case BRAND -> recipient.sendBrand(component);
                case TITLE -> {
                    if (destination instanceof Title title) recipient.sendTitle(component,
                        textFormatter.get().formatting(sender, recipient, title.subtitle()), title.times());
                }
                case TAB_HEADER -> recipient.sendTabHeader(component);
                case TAB_FOOTER -> recipient.sendTabFooter(component);
                case TOAST -> {
                    if (destination instanceof Toast toast) recipient.sendToast(component, toast);
                }
                case HEAD_TEXT -> {
                    if (destination instanceof HeadText headText) recipient.sendHeadText(component, headText);
                }
                case SCREEN_TEXT -> {
                    if (destination instanceof ScreenText screenText) recipient.sendScreenText(component, screenText);
                }
            }
        }
    }

    private void playSound(PlaySoundAction action) {
        List<PlatformPlayer> recipients = collectRecipients(action.allPlayersIsRecipients(),
            false, action.recipient());

        SoundSetting sound = new SoundSetting(action.enable(), action.volume(), action.pitch(),
            action.category(), action.name());

        for (PlatformPlayer recipient : recipients) recipient.playSound(sound);
    }

    private void executeCommand(ExecuteCommandAction action) {
        if (action.command() == null) return;

        List<PlatformPlayer> senders = collectRecipients(action.allPlayersIsSenders(),
            action.consoleIsSender(), action.sender());

        List<String> commands = action.command().asList();

        for (PlatformPlayer sender : senders) {
            boolean isNotOperator = !sender.isOperator();

            if (action.asOperator() && isNotOperator) sender.setOperator(true);

            for (String command : commands)
                sender.executeCommand(command.startsWith("/") ? command.substring(1) : command);

            if (action.asOperator() && isNotOperator) sender.setOperator(false);
        }
    }

    private List<PlatformPlayer> collectRecipients(boolean allPlayersIsRecipients, boolean consoleIsRecipient,
                                                   ValueString players) {
        List<PlatformPlayer> recipients = new ArrayList<>();

        if (consoleIsRecipient) recipients.add(console.get());

        if (players == null) return recipients;

        List<PlatformPlayer> resolvedPlayers = players.asList().stream()
            .map(player -> playerService.get().getPlayer(player))
            .filter(Objects::nonNull)
            .toList();

        if (allPlayersIsRecipients)
            recipients.addAll(playerService.get().getPlayers(resolvedPlayers.toArray(PlatformPlayer[]::new)));
        else recipients.addAll(resolvedPlayers);

        return recipients;
    }
}