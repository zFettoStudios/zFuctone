package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.formatting.TextFormatter;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.platform.console.Console;
import com.zfettostudios.zfuctone.model.context.MessageContext;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class MessageDispatcherImpl implements MessageDispatcher {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.build(TaskScheduler.class,
        ZFuctone::taskScheduler);
    private final LazyInstance<Console> console = LazyInstance.build(Console.class,
        ZFuctone::console);
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(PlatformPlayerService.class,
        ZFuctone::playerService);
    private final LazyInstance<TextFormatter> textFormatter = LazyInstance.build(TextFormatter.class,
        ZFuctone::textFormatter);

    @Override
    public @NonNull MessageDispatcher dispatch(@NonNull MessageContext context) {
        requireNonNull(context, "context");

        taskScheduler.get().runAsync(() -> {
            List<PlatformUser> recipients = collectRecipients(context);
            if (recipients.isEmpty()) return;

            for (PlatformUser recipient : recipients) dispatchToPlayer(context, recipient);
        });

        return this;
    }

    private List<PlatformUser> collectRecipients(MessageContext context) {
        List<PlatformUser> recipients = new ArrayList<>();

        if (context.consoleIsRecipient()) recipients.add(console.get());

        if (context.everyone()) recipients.addAll(playerService.get().getPlayers(context.recipients()));
        else recipients.addAll(List.of(context.recipients()));

        return recipients;
    }

    private void dispatchToPlayer(MessageContext context, PlatformUser recipient) {
        Component component = textFormatter.get().format(FormattingContext.empty()
            .setRawText(context.getMessage().apply(recipient))
            .setSender(context.sender())
            .setRecipient(recipient));
        Destination destination = context.destination();

        switch (destination.type()) {
            case ACTION_BAR -> {
                if (destination instanceof ActionBar actionBar)
                    recipient.dispatchActionBar(component, actionBar.times().stay());
            }
            case BOSS_BAR -> {
                if (destination instanceof BossBar bossBar) recipient.dispatchBossBar(component, bossBar);
            }
            case CHAT -> recipient.dispatchMessage(component);
            case BRAND -> recipient.dispatchBrand(component);
            case TITLE -> {
                if (destination instanceof Title title) {
                    recipient.dispatchTitle(component,
                        textFormatter.get().format(FormattingContext.empty()
                            .setRawText(title.subtitle())
                            .setSender(context.sender())
                            .setRecipient(recipient)),
                        title.times());
                }
            }
            case TAB_HEADER -> recipient.dispatchTabHeader(component);
            case TAB_FOOTER -> recipient.dispatchTabFooter(component);
            case TOAST -> {
                if (destination instanceof Toast toast) recipient.dispatchToast(component, toast);
            }
            case HEAD_TEXT -> {
                if (destination instanceof HeadText headText) recipient.dispatchHeadText(component, headText);
            }
            case SCREEN_TEXT -> {
                if (destination instanceof ScreenText screenText) recipient.dispatchScreenText(component, screenText);
            }
        }
    }
}