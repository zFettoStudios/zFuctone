package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.model.value.text.ComponentImpl;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.module.integration.IntegrationHookEmpty;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ModelFactoryImpl implements ModelFactory {
    private final IntegrationHook emptyIntegrationHook = new IntegrationHookEmpty();

    @Override
    public @NonNull IntegrationHook emptyIntegrationHook() {
        return emptyIntegrationHook;
    }

    @Override
    public @NonNull Component.Builder builderComponent() {
        return new ComponentImpl.ComponentBuilder();
    }

    @Override
    public @NonNull Component buildComponent(@NonNull String text) {
        requireNonNull(text, "text");
        return text.isEmpty() ? ComponentImpl.EMPTY : new ComponentImpl(text);
    }
}
