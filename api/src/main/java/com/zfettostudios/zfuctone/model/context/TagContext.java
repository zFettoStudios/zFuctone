package com.zfettostudios.zfuctone.model.context;

import com.zfettostudios.zfuctone.annotation.NonNull;

public record TagContext(
    @NonNull FormattingContext formattingContext,
    @NonNull String name,
    @NonNull String @NonNull [] arguments
) {
}