package com.zfettostudios.zfuctone.provider;

import com.zfettostudios.zfuctone.exception.NotInitializedException;
import com.zfettostudios.zfuctone.factory.GeneralFactory;
import com.zfettostudios.zfuctone.factory.ModelFactory;
import com.zfettostudios.zfuctone.factory.UtilFactory;
import com.zfettostudios.zfuctone.annotation.NonNull;

public abstract class FactoryProvider {
    protected static ModelFactory modelFactory;
    protected static UtilFactory utilFactory;
    protected static GeneralFactory generalFactory;

    public static @NonNull ModelFactory modelFactory() {
        if (modelFactory == null) throw NotInitializedException.of("modelFactory");

        return modelFactory;
    }

    public static @NonNull UtilFactory utilFactory() {
        if (utilFactory == null) throw NotInitializedException.of("utilFactory");

        return utilFactory;
    }

    public static @NonNull GeneralFactory generalFactory() {
        if (generalFactory == null) throw NotInitializedException.of("generalFactory");

        return generalFactory;
    }
}
