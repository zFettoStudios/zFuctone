package com.zfettostudios.zfuctone.formatter;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public interface TextFormatter {
    @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                  @NonNull String input);
    @NonNull Component formatting(@NonNull PlatformPlayer sender, @NonNull PlatformPlayer recipient,
                                  @NonNull ValueString input);
}