package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.formatting.TextFormatter;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.platform.console.Console;
import com.zfettostudios.zfuctone.model.context.MessageContext;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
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
            List<PlatformPlayer> recipients = collectRecipients(context);
            if (recipients.isEmpty()) return;

            for (PlatformPlayer recipient : recipients)
                dispatchToPlayer(context, recipient);
        });

        return this;
    }

    private List<PlatformPlayer> collectRecipients(MessageContext context) {
        List<PlatformPlayer> recipients = new ArrayList<>();

        if (context.consoleIsRecipient()) recipients.add(console.get());

        if (context.everyone()) recipients.addAll(playerService.get().getPlayers(context.recipients()));
        else recipients.addAll(List.of(context.recipients()));

        return recipients;
    }

    private void dispatchToPlayer(MessageContext context, PlatformPlayer recipient) {
        Component component = textFormatter.get().format(FormattingContext.build()
            .setRawText(context.getMessage().apply(recipient))
            .setSender(context.sender())
            .setRecipient(recipient));
        Destination destination = context.destination();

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
                if (destination instanceof Title title) {
                    recipient.sendTitle(component,
                        textFormatter.get().format(FormattingContext.build()
                            .setRawText(title.subtitle())
                            .setSender(context.sender())
                            .setRecipient(recipient)),
                        title.times());
                }
            }
            case TAB_HEADER -> recipient.sendTabHeader(component);
            case TAB_FOOTER -> recipient.sendTabFooter(component);
            case TOAST -> {
                if (destination instanceof Toast toast) recipient.sendToast(component, toast);
            }
        }
    }
}