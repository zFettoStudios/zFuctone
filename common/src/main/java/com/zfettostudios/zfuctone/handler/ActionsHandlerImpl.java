package com.zfettostudios.zfuctone.handler;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.exception.ReloadException;
import com.zfettostudios.zfuctone.formatting.TextFormatter;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.action.ConditionAction;
import com.zfettostudios.zfuctone.model.value.text.Component;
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
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.model.value.action.Action;

import java.util.List;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ActionsHandlerImpl implements ActionsHandler {
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(PlatformPlayerService.class,
        ZFuctone::playerService);
    private final LazyInstance<Console> console = LazyInstance.build(Console.class,
        ZFuctone::console);
    private final LazyInstance<TextFormatter> textFormatter = LazyInstance.build(TextFormatter.class,
        ZFuctone::textFormatter);

    @Override
    public @NonNull ActionsHandler process(@NonNull Actions actions, @NonNull FormattingContext context) {
        requireNonNull(actions, "actions");
        requireNonNull(context, "context");

        if (context.getSender() == null || !actions.enable()) return this;

        for (Action action : actions.values()) {
            if (!action.enable()) continue;

            switch (action.type()) {
                case SEND_MESSAGE -> {
                    if (action instanceof SendMessageAction sendMessageAction)
                        sendMessage(sendMessageAction, context);
                }
                case SUDO_MESSAGE -> {
                    if (action instanceof SudoMessageAction sudoMessageAction)
                        sudoMessage(sudoMessageAction, context);
                }
                case PLAY_SOUND -> {
                    if (action instanceof PlaySoundAction playSoundAction)
                        playSound(playSoundAction, context);
                }
                case SEND_TO_SERVER -> {
                    if (action instanceof SendToServerAction sendToServerAction)
                        sendToServer(sendToServerAction, context);
                }
                case EXECUTE_COMMAND -> {
                    if (action instanceof ExecuteCommandAction executeCommandAction)
                        executeCommand(executeCommandAction, context);
                }
                case GIVE_PERMISSION, TAKE_PERMISSION -> {
                    if (action instanceof PermissionAction permissionAction)
                        permissionAction(permissionAction, context);
                }
                case CORE_COMPONENT -> {
                    if (action instanceof CoreComponentAction coreComponentAction)
                        coreComponent(coreComponentAction, context);
                }
                case CONDITION -> {
                    if (action instanceof ConditionAction conditionAction) condition(conditionAction, context);
                }
            }
        }

        return this;
    }

    private void condition(ConditionAction action, FormattingContext context) {
        if (checkCondition(action, context)) process(action.on().trueActions(), context);
        else process(action.on().falseActions(), context);
    }

    private boolean checkCondition(ConditionAction action, FormattingContext context) {
        return switch (action.condition().type()) {
            case DEFAULT -> false;
            case PERMISSION -> {
                String permission = action.condition().valueString();
                if (permission == null || permission.isEmpty()) yield false;

                yield true;
            }
            case BLOCKS -> false;
        };
    }

    private void coreComponent(CoreComponentAction action, FormattingContext context) {
        ZFuctone zfuctone = ZFuctoneProvider.get();
        CoreComponentAction.ComponentType componentType = action.componentType();

        try {
            switch (action.lifecycleType()) {
                case RELOAD -> {
                    switch (componentType) {
                        case ALL -> zfuctone.reload();
                        case FILE -> zfuctone.fileFacade().reload();
                        case COMMAND -> zfuctone.commandConstructor().reload();
                        case MODULE -> zfuctone.moduleController().reload();
                    }
                }
                case ENABLE -> {
                    switch (componentType) {
                        case ALL -> zfuctone.enable();
                        case FILE -> zfuctone.fileFacade().enable();
                        case COMMAND -> zfuctone.commandConstructor().enable();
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

    private void permissionAction(PermissionAction action, FormattingContext context) {
        List<PlatformUser> targets = collectTargets(action.targets(), context);
        if (targets.isEmpty()) return;

        ListOrString permission = action.permission();
        if (permission.isEmpty()) return;

        if (action.type() == Action.Type.TAKE_PERMISSION)
            for (PlatformUser target : targets) target.takePermission(permission);
        else if (action.type() == Action.Type.GIVE_PERMISSION)
            for (PlatformUser target : targets) target.givePermission(permission);
    }

    private void executeCommand(ExecuteCommandAction action, FormattingContext context) {
        List<PlatformUser> senders = collectTargets(action.senders(), context);
        if (senders.isEmpty()) return;

        for (PlatformUser sender : senders) {
            context.setRawText(action.command());
            context.setSender(sender);
            context.setRecipient(sender);

            ListOrString commands = textFormatter.get().formatOnlyPlaceholders(context);
            boolean isNotOperator = action.asOperator() && !sender.isOperator();

            if (isNotOperator) sender.setOperator(true);

            sender.executeCommand(commands);

            if (isNotOperator) sender.setOperator(false);
        }
    }

    private void sendToServer(SendToServerAction action, FormattingContext context) {
        List<PlatformUser> targets = collectTargets(action.targets(), context);
        if (targets.isEmpty()) return;

        String server = textFormatter.get().formatOnlyPlaceholders(context.setRawText(ListOrString.build(action.server()))).asString();

        for (PlatformUser target : targets) target.sendToServer(server);
    }

    private void playSound(PlaySoundAction action, FormattingContext context) {
        List<PlatformUser> recipients = collectTargets(action.recipients(), context);
        if (recipients.isEmpty()) return;

        for (PlatformUser recipient : recipients) recipient.playSound(action);
    }

    private void sudoMessage(SudoMessageAction action, FormattingContext context) {
        List<PlatformUser> senders = collectTargets(action.senders(), context);
        if (senders.isEmpty()) return;

        ListOrString message = action.message();

        for (PlatformUser sender : senders)
            sender.sudoMessage(textFormatter.get().format(context.setSender(sender).setRawText(message)));
    }

    private void sendMessage(SendMessageAction action, FormattingContext context) {
        List<PlatformUser> recipients = collectTargets(action.recipients(), context);
        if (recipients.isEmpty()) return;

        ListOrString message = action.message();

        for (PlatformUser recipient : recipients) {
            context.setRecipient(recipient);
            context.setRawText(message);

            Component component = textFormatter.get().format(context);

            switch (action.destination().type()) {
                case CHAT -> recipient.dispatchMessage(component);
                case BRAND -> recipient.dispatchBrand(component);
                case TAB_HEADER -> recipient.dispatchTabHeader(component);
                case TAB_FOOTER -> recipient.dispatchTabFooter(component);
                case TOAST -> {
                    if (action.destination() instanceof Toast toast) recipient.dispatchToast(component, toast);
                }
                case TITLE -> {
                    if (action.destination() instanceof Title title) {
                        recipient.dispatchTitle(component,
                            textFormatter.get().format(context.setRawText(title.subtitle())), title.times());
                    }
                }
                case ACTION_BAR ->  {
                    if (action.destination() instanceof ActionBar actionBar)
                        recipient.dispatchActionBar(component, actionBar.times().stay());
                }
                case BOSS_BAR ->   {
                    if (action.destination() instanceof BossBar bossBar)
                        recipient.dispatchBossBar(component, bossBar);
                }
                case HEAD_TEXT -> {
                    if (action.destination() instanceof HeadText headText)
                        recipient.dispatchHeadText(component, headText);
                }
                case SCREEN_TEXT -> {
                    if (action.destination() instanceof ScreenText screenText)
                        recipient.dispatchScreenText(component, screenText);
                }
            }
        }
    }

    private List<PlatformUser> collectTargets(Targets targets, FormattingContext context) {
        context.setRawText(ListOrString.build(targets.condition().valueString()));
        targets.condition().valueString(textFormatter.get().formatOnlyPlaceholders(context).asString());

        context.setRawText(targets.values());
        targets.values(textFormatter.get().formatOnlyPlaceholders(context));

        return playerService.get().getPlayers(targets);
    }
}