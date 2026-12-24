package com.zfettostudios.zfuctone.factory;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.formatting.format.TextColor;
import com.zfettostudios.zfuctone.formatting.format.TextColorImpl;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.module.command.MainCommand;

public class GeneralFactoryImpl implements GeneralFactory {
    @Override
    public @NonNull TextColor buildTextColorPermanent(int hex, @NonNull String name) {
        return TextColorImpl.buildPermanent(hex, name);
    }

    @Override
    public @NonNull TextColor buildTextColor(int hex, @NonNull String name) {
        return new TextColorImpl(hex, name);
    }

    @Override
    public CommandValue buildDefaultMainCommand() {
        return new MainCommand();
    }
}
