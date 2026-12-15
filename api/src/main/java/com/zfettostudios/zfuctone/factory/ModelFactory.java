package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.formatting.resolver.TagResolver;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;
import java.util.function.Function;

public interface ModelFactory {
    @NonNull FormattingContext buildFormattingContext();

    @NonNull ValueString buildValueString();
    @NonNull ValueString buildValueString(@NonNull String string);
    @NonNull ValueString buildValueString(@NonNull List<String> list);
    @NonNull ValueString buildValueString(@NonNull String... list);

    @NonNull IntegrationHook<?> emptyIntegrationHook();

    @NonNull Component.Builder builderComponent();

    @NonNull TagResolver buildTagResolver(@NonNull Function<@NonNull FormattingContext, @Nullable String> getMessage);
    @NonNull TagResolver buildTagResolver();
}