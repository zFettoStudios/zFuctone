package com.zfettostudios.zfuctone.dispatcher;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.logging.ZLogger;
import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.module.integration.miniplaceholders.MiniPlaceholdersModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.RenderProvider;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class MessageDispatcherImpl implements MessageDispatcher {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class).get(ZFuctone::taskScheduler).build();
    private final LazyInstance<ZLogger> logger = LazyInstance.builder(ZLogger.class).get(ZFuctone::logger).build();
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.builder(PlatformPlayerService.class).get(ZFuctone::playerService).build();
    private final LazyInstance<MiniPlaceholdersModule> miniPlaceholders = LazyInstance.builder(MiniPlaceholdersModule.class).get(zfuctone -> zfuctone.moduleController().get(MiniPlaceholdersModule.class)).build();
    private final LazyInstance<PlaceholderAPIModule> placeholderAPI = LazyInstance.builder(PlaceholderAPIModule.class).get(zfuctone -> zfuctone.moduleController().get(PlaceholderAPIModule.class)).build();
    private final LazyInstance<RenderProvider> renderProvider = LazyInstance.builder(RenderProvider.class).get(ZFuctone::renderProvider).build();

    @Override
    public @NonNull MessageDispatcher dispatch(@NonNull PlatformPlayer sender, @NonNull GetMessage getMessage,
                                               @NonNull Destination destination, @NonNull PlatformPlayer... recipients) {
        for (PlatformPlayer recipient : recipients) {
            if (recipient.isPlayer()) dispatchAsyncToPlayer(sender, recipient, getMessage, destination);
            else logger.get().info(formatPlaceholders(sender, getMessage.apply(logger.get())));
        }

        return this;
    }

    @Override
    public @NonNull MessageDispatcher dispatchEveryone(@NonNull PlatformPlayer sender, @NonNull GetMessage getMessage,
                                                       @NonNull Destination destination) {
        List<PlatformPlayer> recipients = playerService.get().getOnlinePlayers();

        taskScheduler.get().runAsync(() -> {
            Component component = formatPlaceholders(sender, getMessage.apply(logger.get()));
            if (component == null) {
                logger.get().warn("The message component is null for the Console (check the localization configuration)");
                return;
            }

            logger.get().info(component);
        });

        for (PlatformPlayer recipient : recipients) dispatchAsyncToPlayer(sender, recipient, getMessage, destination);

        return this;
    }

    private void dispatchAsyncToPlayer(PlatformPlayer sender, PlatformPlayer recipient, GetMessage getMessage, Destination destination) {
        taskScheduler.get().runAsync(() -> {
            String message = getMessage.apply(sender);

            taskScheduler.get().runSync(() -> {
                Component component = formatPlaceholders(sender, message);
                if (component == null) {
                    logger.get().warn("The message component is null for the recipient \"{}\" (check the localization configuration)",
                        recipient.getNickname());
                    return;
                }

                switch (destination.type()) {
                    case ACTION_BAR -> {
                        if (destination instanceof ActionBar(Times times))
                            renderProvider.get().actionBarRender().render(recipient, component, times.stay());
                    }
                    case BOSS_BAR -> {
                        if (destination instanceof BossBar bossBar)
                            renderProvider.get().bossBarRender().render(recipient, component, bossBar);
                    }
                    case CHAT -> recipient.dispatchMessage(component);
                    case BRAND -> renderProvider.get().brandRender().render(recipient, component);
                    case TITLE, SUBTITLE -> {
                        if (!(destination instanceof Title(Destination.Type type, String subtext, Times times))) return;

                        Component subtitle = formatPlaceholders(sender, subtext);

                        if (type == Destination.Type.TITLE)
                            renderProvider.get().titleRender().render(recipient, component, subtitle, times);
                        else renderProvider.get().titleRender().render(recipient, subtitle, component, times);
                    }
                    case TAB_HEADER -> renderProvider.get().tabListRender().renderHeader(recipient, component);
                    case TAB_FOOTER -> renderProvider.get().tabListRender().renderFooter(recipient, component);
                    case TOAST -> {
                        if (destination instanceof Toast toast)
                            renderProvider.get().toastRender().render(recipient, component,
                                formatPlaceholders(sender, toast.subtext()), toast);
                    }
                }
            });
        });
    }

    private Component formatPlaceholders(PlatformPlayer sender, String message) {
        if (message == null || message.isEmpty()) return null;

        return miniPlaceholders.get().setPlaceholders(sender, placeholderAPI.get().setPlaceholders(sender, message));
    }
}