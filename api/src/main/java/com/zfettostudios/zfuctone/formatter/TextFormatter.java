package com.zfettostudios.zfuctone.formatter;

import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.text.Component;

public interface TextFormatter {
    @NonNull Component formatting(@NonNull FormattingContext context);
}