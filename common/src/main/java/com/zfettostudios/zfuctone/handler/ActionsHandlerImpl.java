package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.exception.ReloadException;
import com.zfettostudios.zfuctone.formatter.TextFormatter;
import com.zfettostudios.zfuctone.logging.ZLogger;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.action.ExecuteCommandAction;
import com.zfettostudios.zfuctone.model.value.action.LifecycleCoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.PermissionAction;
import com.zfettostudios.zfuctone.model.value.action.PlaySoundAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.action.SudoMessageAction;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.string.ValueString;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;
import com.zfettostudios.zfuctone.model.value.action.Action;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ActionsHandlerImpl implements ActionsHandler {
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class)
        .get(ZFuctone::playerService)
        .build();
    private final LazyInstance<ZLogger> logger = LazyInstance.builder(ZLogger.class)
        .get(ZFuctone::logger)
        .build();
    private final LazyInstance<TextFormatter> textFormatter = LazyInstance.builder(TextFormatter.class)
        .get(ZFuctone::textFormatter)
        .build();

    @Override
    public @NonNull ActionsHandler handler(@NonNull PlatformPlayer sender, @NonNull Actions actions) {
        if (!actions.enable()) return this;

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
                case GRANT_PERMISSION, TAKE_PERMISSION -> {
                    if (action instanceof PermissionAction permissionAction)
                        permissionAction(permissionAction);
                }
                case SUDO_MESSAGE -> {
                    if (action instanceof SudoMessageAction sudoMessageAction)
                        sudoMessage(sender, sudoMessageAction);
                }
                case RELOAD_CORE_COMPONENT, DISABLE_CORE_COMPONENT, ENABLE_CORE_COMPONENT -> {
                    if (action instanceof LifecycleCoreComponentAction lifecycleCoreComponentAction)
                        lifecycleCoreComponent(lifecycleCoreComponentAction);
                }
            }
        }

        return this;
    }

    private void lifecycleCoreComponent(LifecycleCoreComponentAction action) {
        if (action.type() == Action.Type.RELOAD_CORE_COMPONENT) {
            if (action.componentType() == LifecycleCoreComponentAction.ComponentType.ALL) {
                try {
                    ZFuctoneProvider.get().reload();
                } catch (ReloadException e) {
                    ZFuctoneProvider.get().logger().warn("Reload failed: {}", e.getMessage());
                }
            }
        }
        else if (action.type() == Action.Type.ENABLE_CORE_COMPONENT) {
            if (action.componentType() == LifecycleCoreComponentAction.ComponentType.ALL)
                ZFuctoneProvider.get().enable();
        }
        else if (action.type() == Action.Type.DISABLE_CORE_COMPONENT) {
            if (action.componentType() == LifecycleCoreComponentAction.ComponentType.ALL)
                ZFuctoneProvider.get().disable();
        }
    }

    private void sudoMessage(PlatformPlayer sender, SudoMessageAction action) {
        List<PlatformPlayer> senders = collectRecipients(action.allPlayersIsSenders(),
            false, action.sender());

        for (PlatformPlayer player : senders)
            player.sudoMessage(textFormatter.get().formatting(sender, player, action.message()));
    }

    private void permissionAction(PermissionAction action) {
        List<PlatformPlayer> targets = collectRecipients(action.allPlayersIsTargets(),
            false, action.target());

        for (PlatformPlayer target : targets) {
            if (action.type() == Action.Type.GRANT_PERMISSION) target.grantPermission(action.permission());
            else target.takePermission(action.permission());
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
            }
        }
    }

    private void playSound(PlaySoundAction action) {
        List<PlatformPlayer> recipients = collectRecipients(action.allPlayersIsRecipients(),
            false, action.recipient());

        for (PlatformPlayer recipient : recipients) recipient.playSound(action);
    }

    @Deprecated
    private void executeCommand(ExecuteCommandAction action) {
        List<PlatformPlayer> senders = collectRecipients(action.allPlayersIsSenders(),
            action.consoleIsSender(), action.sender());

        List<String> commands = action.command().asList();

        for (PlatformPlayer sender : senders) {
            boolean isNotOperator = !sender.isOperator();

            if (action.asOperator() && isNotOperator) sender.setOperator(true);

            for (String command : commands) sender.executeCommand(command.replace("/", ""));

            if (action.asOperator() && isNotOperator) sender.setOperator(false);
        }
    }

    private List<PlatformPlayer> collectRecipients(boolean allPlayersIsRecipients, boolean consoleIsRecipient,
                                                   ValueString players) {
        List<PlatformPlayer> recipients = new ArrayList<>();

        if (consoleIsRecipient) recipients.add(logger.get());

        List<PlatformPlayer> resolvedPlayers = players.asList().stream()
            .map(player -> playerService.get().getPlatformPlayer(player))
            .filter(Objects::nonNull)
            .toList();

        if (allPlayersIsRecipients)
            recipients.addAll(playerService.get().getPlatformPlayers(resolvedPlayers.toArray(PlatformPlayer[]::new)));
        else recipients.addAll(resolvedPlayers);

        return recipients;
    }
}