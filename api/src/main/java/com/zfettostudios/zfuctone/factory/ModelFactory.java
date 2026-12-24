package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ModelFactory {
    @NonNull FormattingContext emptyFormattingContext();

    @NonNull IntegrationHook emptyIntegrationHook();

    @NonNull Component.Builder builderComponent();
    @NonNull Component buildComponent(@NonNull String text);
    @NonNull Component emptyComponent();
}