package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.annotation.Nullable;
import com.zfettostudios.zfuctone.formatting.resolver.TagResolver;
import com.zfettostudios.zfuctone.model.context.FormattingContext;
import com.zfettostudios.zfuctone.model.context.FormattingContextImpl;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.model.value.text.ValueStringImpl;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.module.integration.IntegrationHookEmpty;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.List;
import java.util.function.Function;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ModelFactoryImpl implements ModelFactory {
    private final IntegrationHook emptyIntegrationHook = new IntegrationHookEmpty();

    @Override
    public @NonNull FormattingContext buildFormattingContext() {
        return new FormattingContextImpl();
    }

    @Override
    public @NonNull ValueString buildValueString() {
        return new ValueStringImpl();
    }

    @Override
    public @NonNull ValueString buildValueString(@NonNull String input) {
        return new ValueStringImpl(requireNonNull(input, "input"));
    }

    @Override
    public @NonNull ValueString buildValueString(@NonNull List<String> list) {
        return new ValueStringImpl(requireNonNull(list, "list"));
    }

    @Override
    public @NonNull IntegrationHook emptyIntegrationHook() {
        return emptyIntegrationHook;
    }
}
