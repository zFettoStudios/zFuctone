package com.zfettostudios.zfuctone.module.integration.miniplaceholders;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.platform.registry.PlaceholderRegistry;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.service.PlatformPlayerService;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import io.github.miniplaceholders.api.Expansion;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public class MiniPlaceholdersIntegration implements IntegrationHook<MiniPlaceholdersIntegration> {
    private final LazyInstance<PlaceholderRegistry> placeholderRegistry = LazyInstance.build(PlaceholderRegistry.class,
        ZFuctone::placeholderRegistry);
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(PlatformPlayerService.class,
        ZFuctone::playerService);
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.build(TaskScheduler.class,
        ZFuctone::taskScheduler);

    private final IntegrationConfig.MiniPlaceholders config = ZFuctoneProvider.get().fileFacade().integration().miniplaceholders();
    private final Expansion expansion = createExpansion();

    @Override
    public @NonNull MiniPlaceholdersIntegration hook() {
        taskScheduler.get().runSync(expansion::register).join();
        return this;
    }

    @Override
    public @NonNull MiniPlaceholdersIntegration unhook() {
        taskScheduler.get().runSync(expansion::unregister).join();
        return this;
    }

    private Expansion createExpansion() {
        Expansion.Builder builder = Expansion.builder(config.identifier())
            .author(BuildConstant.PROJECT_NAME)
            .version(BuildConstant.PROJECT_VERSION);

        for (Map<String, Function<FormattingContext, String>> modulePlaceholders
            : placeholderRegistry.get().getPlaceholders().values()) {
            for (Map.Entry<String, Function<FormattingContext, String>> placeholder : modulePlaceholders.entrySet()) {
                builder.audiencePlaceholder(placeholder.getKey(), (Audience audience, ArgumentQueue argument, Context context) -> {
                    Optional<UUID> uuid = audience.get(Identity.UUID);
                    if (uuid.isEmpty()) return Tag.preProcessParsed("");

                    PlatformPlayer sender = playerService.get().getPlayer(uuid.get());
                    if (sender == null) return Tag.preProcessParsed("");

                    FormattingContext formattingContext = FormattingContext.build();
                    formattingContext.setSender(sender);

                    return Tag.preProcessParsed(placeholder.getValue().apply(formattingContext));
                });
            }
        }

        return builder.build();
    }
}
