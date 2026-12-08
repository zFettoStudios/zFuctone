package com.zfettostudios.zfuctone.formatter;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import com.zfettostudios.zfuctone.module.integration.miniplaceholders.MiniPlaceholdersModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public class TextFormatterImpl implements TextFormatter {
    private final LazyInstance<MiniPlaceholdersModule> miniPlaceholders = LazyInstance.builder(MiniPlaceholdersModule.class)
        .get(zfuctone -> zfuctone.moduleController().get(MiniPlaceholdersModule.class))
        .build();
    private final LazyInstance<PlaceholderAPIModule> placeholderAPI = LazyInstance.builder(PlaceholderAPIModule.class)
        .get(zfuctone -> zfuctone.moduleController().get(PlaceholderAPIModule.class))
        .build();

    @Override
    public @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                         @NonNull String input) {
        return miniPlaceholders.get().setPlaceholders(sender,
            placeholderAPI.get().setPlaceholders(sender, input));
    }

    @Override
    public @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                         @NonNull ValueString input) {
        return miniPlaceholders.get().setPlaceholders(sender,
            placeholderAPI.get().setPlaceholders(sender, input.asString()));
    }
}
