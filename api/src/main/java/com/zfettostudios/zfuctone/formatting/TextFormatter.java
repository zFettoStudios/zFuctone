package com.zfettostudios.zfuctone.formatting;

import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.Component;

public interface TextFormatter {
    @NonNull Component format(@NonNull String string, @NonNull FormattingContext context);
    @NonNull String formatOnlyPlaceholders(@NonNull String string, @NonNull FormattingContext context);
}