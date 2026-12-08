package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.formatter.TextFormatter;
import com.zfettostudios.zfuctone.logging.ZLogger;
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
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class MessageDispatcherImpl implements MessageDispatcher {

    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class)
        .get(ZFuctone::taskScheduler)
        .build();
    private final LazyInstance<ZLogger> logger = LazyInstance.builder(ZLogger.class)
        .get(ZFuctone::logger)
        .build();
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class)
        .get(ZFuctone::playerService)
        .build();
    private final LazyInstance<TextFormatter> textFormatter = LazyInstance.builder(TextFormatter.class)
        .get(ZFuctone::textFormatter)
        .build();

    @Override
    public @NonNull MessageDispatcher dispatch(@NonNull MessageContext context) {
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

        if (context.consoleIsRecipient()) recipients.add(logger.get());

        if (context.everyone()) recipients.addAll(playerService.get().getPlatformPlayers(context.recipients()));
        else recipients.addAll(List.of(context.recipients()));

        return recipients;
    }

    private void dispatchToPlayer(MessageContext context, PlatformPlayer recipient) {
        String message = context.getMessage().apply(recipient);

        Component component = textFormatter.get().formatting(context.sender(), recipient, message);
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
                if (destination instanceof Title title)
                    recipient.sendTitle(component, textFormatter.get().formatting(context.sender(),
                        recipient, title.subtitle()), title.times());
            }
            case TAB_HEADER -> recipient.sendTabHeader(component);
            case TAB_FOOTER -> recipient.sendTabFooter(component);
            case TOAST -> {
                if (destination instanceof Toast toast) recipient.sendToast(component, toast);
            }
        }
    }
}