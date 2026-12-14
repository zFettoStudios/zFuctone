package com.zfettostudios.zfuctone.module.integration.placeholderapi;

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
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class BukkitPlaceholderAPIIntegration extends PlaceholderExpansion implements IntegrationHook<BukkitPlaceholderAPIIntegration> {
    private final LazyInstance<PlaceholderRegistry> placeholderRegistry = LazyInstance.build(PlaceholderRegistry.class, ZFuctone::placeholderRegistry);
    private final LazyInstance<PlatformPlayerService> playerService = LazyInstance.build(PlatformPlayerService.class, ZFuctone::playerService);
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.build(TaskScheduler.class, ZFuctone::taskScheduler);

    private final IntegrationConfig.PlaceholderAPI config = ZFuctoneProvider.get().fileFacade().integration().placeholderapi();
    private String identifier;

    @Override
    public @NotNull String getIdentifier() {
        return identifier;
    }

    @Override
    public @NotNull String getAuthor() {
        return BuildConstant.PROJECT_NAME;
    }

    @Override
    public @NotNull String getVersion() {
        return BuildConstant.PROJECT_VERSION;
    }

    @Override
    public @NonNull List<String> getPlaceholders() {
        return placeholderRegistry.get().getPlaceholderAPIPlaceholders();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @NonNull BukkitPlaceholderAPIIntegration hook() {
        identifier = config.identifier();

        taskScheduler.get().runSync(this::register).join();
        return this;
    }

    @Override
    public @NonNull BukkitPlaceholderAPIIntegration unhook() {
        taskScheduler.get().runSync(this::unregister).join();
        return this;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        params = params.toLowerCase();
        FormattingContext context = FormattingContext.build(params);

        if (player == null) return null;

        PlatformPlayer platformPlayer = playerService.get().getPlayer(player.getUniqueId());
        if (platformPlayer == null) return null;

        context.setSender(platformPlayer);

        for (Map<String, Function<FormattingContext, String>> modulePlaceholders : placeholderRegistry.get().getPlaceholders().values()) {
            for (Map.Entry<String, Function<FormattingContext, String>> entry : modulePlaceholders.entrySet())
                if (params.equals(entry.getKey())) return entry.getValue().apply(context);
        }

        return null;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (offlinePlayer == null || !offlinePlayer.isOnline()) return onPlaceholderRequest(null, params);
        return onPlaceholderRequest(offlinePlayer.getPlayer(), params);
    }
}
