package com.zfettostudios.zfuctone.formatting;

import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.module.integration.miniplaceholders.MiniPlaceholdersModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class TextFormatterImpl implements TextFormatter {
    private final LazyInstance<MiniPlaceholdersModule> miniPlaceholders = LazyInstance.build(MiniPlaceholdersModule.class,
        zfuctone -> zfuctone.moduleController().get(MiniPlaceholdersModule.class));
    private final LazyInstance<PlaceholderAPIModule> placeholderAPI = LazyInstance.build(PlaceholderAPIModule.class,
        zfuctone -> zfuctone.moduleController().get(PlaceholderAPIModule.class));

    @Override
    public @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                         @NonNull String input) {
        requireNonNull(sender, "sender");
        requireNonNull(recipient, "recipient");

        return miniPlaceholders.get().setPlaceholders(sender,
            placeholderAPI.get().setPlaceholders(sender, requireNonNull(input, "input")));
    }

    @Override
    public @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                         @NonNull ValueString input) {
        requireNonNull(sender, "sender");
        requireNonNull(recipient, "recipient");

        return miniPlaceholders.get().setPlaceholders(sender,
            placeholderAPI.get().setPlaceholders(sender, requireNonNull(input, "input").asString()));
    }
}
