package com.zfettostudios.zfuctone.provider;

import com.zfettostudios.zfuctone.exception.NotInitializedException;
import com.zfettostudios.zfuctone.factory.ModelFactory;
import com.zfettostudios.zfuctone.factory.PlatformPlayerFactory;
import com.zfettostudios.zfuctone.factory.UtilFactory;
import com.zfettostudios.zfuctone.annotation.NonNull;

public abstract class FactoryProvider {
    protected static ModelFactory modelFactory;
    protected static UtilFactory utilFactory;
    protected static PlatformPlayerFactory playerFactory;

    public static @NonNull ModelFactory modelFactory() {
        if (modelFactory == null) throw NotInitializedException.of("modelFactory");

        return modelFactory;
    }

    public static @NonNull UtilFactory utilFactory() {
        if (utilFactory == null) throw NotInitializedException.of("utilFactory");

        return utilFactory;
    }

    public static @NonNull PlatformPlayerFactory playerFactory() {
        if (playerFactory == null) throw NotInitializedException.of("playerFactory");

        return playerFactory;
    }
}
