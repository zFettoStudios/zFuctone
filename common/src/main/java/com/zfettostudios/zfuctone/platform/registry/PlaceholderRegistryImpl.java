package com.zfettostudios.zfuctone.platform.registry;

import lombok.Getter;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

public class PlaceholderRegistryImpl implements PlaceholderRegistry {
    private final LazyInstance<FileFacade> fileFacade = LazyInstance.build(FileFacade.class, ZFuctone::fileFacade);

    @Getter
    private final Map<Class<?>, Map<String, Function<FormattingContext, String>>> placeholders = new ConcurrentHashMap<>();
    @Getter
    private final List<String> placeholderAPIPlaceholders = new CopyOnWriteArrayList<>();
    private final PlaceholderConfig config = fileFacade.get().placeholder();
    private final IntegrationConfig.PlaceholderAPI placeholderAPIConfig = fileFacade.get().integration().placeholderapi();

    @Override
    public @NonNull PlaceholderRegistry register(@NonNull Class<?> moduleClass, @NonNull String name, @NonNull String permission,
                                                 @NonNull Function<@NonNull FormattingContext, @Nullable String> handler) {
        if (!config.enable()) return this;

        createPlaceholderAPIPlaceholder(name);

        Map<String, Function<FormattingContext, String>> modulePlaceholders = placeholders.get(moduleClass);
        if (modulePlaceholders == null) modulePlaceholders = new ConcurrentHashMap<>();

        modulePlaceholders.put(name, context -> {
            PlatformPlayer player = context.getSender();
            if (player == null || !player.hasPermission(permission)) return null;

            return handler.apply(context);
        });

        placeholders.put(moduleClass, modulePlaceholders);

        return this;
    }

    @Override
    public @NonNull PlaceholderRegistry register(@NonNull Class<?> moduleClass, @NonNull String name,
                                                 @NonNull Function<@NonNull FormattingContext, @Nullable String> handler) {
        if (!config.enable()) return this;

        createPlaceholderAPIPlaceholder(name);

        Map<String, Function<FormattingContext, String>> modulePlaceholders = placeholders.get(moduleClass);
        if (modulePlaceholders == null) modulePlaceholders = new ConcurrentHashMap<>();

        modulePlaceholders.put(name, handler);

        placeholders.put(moduleClass, modulePlaceholders);

        return this;
    }

    @Override
    public @NonNull PlaceholderRegistry unregister(@NonNull String name) {
        placeholderAPIPlaceholders.remove(name);
        placeholders.values().forEach(modulePlaceholders -> modulePlaceholders.remove(name));

        return this;
    }

    @Override
    public @NonNull PlaceholderRegistry unregister(@NonNull Class<?> moduleClass, @NonNull String name) {
        Map<String, Function<FormattingContext, String>> modulePlaceholders = placeholders.get(moduleClass);
        if (modulePlaceholders == null) return this;

        modulePlaceholders.remove(name);

        return this;
    }

    @Override
    public @NonNull PlaceholderRegistry unregisterAll(@NonNull Class<?> moduleClass) {
        placeholders.remove(moduleClass);

        return this;
    }

    @Override
    public @NonNull PlaceholderRegistry unregisterAll() {
        placeholderAPIPlaceholders.clear();
        placeholders.clear();

        return this;
    }

    @Override
    public @Nullable Function<@NonNull FormattingContext, @Nullable String> get(@NonNull String name) {
        for (Map<String, Function<FormattingContext, String>> modulePlaceholders : placeholders.values()) {
            Function<FormattingContext, String> placeholder = modulePlaceholders.get(name);
            if (placeholder != null) return placeholder;
        }

        return null;
    }

    @Override
    public @Nullable Function<@NonNull FormattingContext, @Nullable String> get(@NonNull Class<?> moduleClass, @NonNull String name) {
        Map<String, Function<FormattingContext, String>> modulePlaceholders = placeholders.get(moduleClass);
        if (modulePlaceholders == null) return null;

        return modulePlaceholders.get(name);
    }

    @Override
    public @Nullable Map<String, Function<@NonNull FormattingContext, @Nullable String>> getPlaceholders(@NonNull Class<?> moduleClass) {
        return placeholders.get(moduleClass);
    }

    private void createPlaceholderAPIPlaceholder(String name) {
        if (!config.enable() || !placeholderAPIConfig.enable()) return;

        placeholderAPIPlaceholders.add("%" + placeholderAPIConfig.identifier() + "_" + name + "%");
    }
}
