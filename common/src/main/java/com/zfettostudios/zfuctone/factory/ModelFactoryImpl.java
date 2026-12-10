package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.model.context.PlaceholderContext;
import com.zfettostudios.zfuctone.model.context.PlaceholderContextImpl;
import com.zfettostudios.zfuctone.model.value.string.ValueString;
import com.zfettostudios.zfuctone.model.value.string.ValueStringImpl;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.module.integration.IntegrationHookEmpty;
import org.jspecify.annotations.NonNull;

import java.util.List;

import static java.util.Objects.requireNonNull;

public class ModelFactoryImpl implements ModelFactory {
    private final IntegrationHookEmpty emptyIntegrationHook = new IntegrationHookEmpty();

    @Override
    public @NonNull PlaceholderContext buildPlaceholderContext() {
        return new PlaceholderContextImpl();
    }

    @Override
    public @NonNull PlaceholderContext buildPlaceholderContext(@NonNull String rawtext) {
        return new PlaceholderContextImpl(requireNonNull(rawtext, "rawtext"));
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
    public @NonNull IntegrationHook<?> emptyIntegrationHook() {
        return emptyIntegrationHook;
    }
}
