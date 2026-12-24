package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.model.context.TagContext;

import java.util.Map;
import java.util.function.Function;

public interface PlaceholderRegistry {
    @NonNull PlaceholderRegistry register(@NonNull Class<?> moduleClass, @NonNull String name, @NonNull String permission,
                                 @NonNull Function<@NonNull TagContext, @Nullable String> handler);

    @NonNull PlaceholderRegistry register(@NonNull Class<?> moduleClass, @NonNull String name,
                                 @NonNull Function<@NonNull TagContext, @Nullable String> handler);

    @NonNull PlaceholderRegistry unregister(@NonNull String name);

    @NonNull PlaceholderRegistry unregister(@NonNull Class<?> moduleClass, @NonNull String name);

    @NonNull PlaceholderRegistry unregisterAll(@NonNull Class<?> moduleClass);

    @NonNull PlaceholderRegistry unregisterAll();

    @Nullable Function<@NonNull TagContext, @Nullable String> get(@NonNull String name);

    @Nullable Function<@NonNull TagContext, @Nullable String> get(@NonNull Class<?> moduleClass,
                                                                         @NonNull String name);

    @NonNull Map<String, Function<@NonNull TagContext, @Nullable String>> getPlaceholders();
}