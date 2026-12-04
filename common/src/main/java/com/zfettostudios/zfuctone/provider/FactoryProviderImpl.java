package com.zfettostudios.zfuctone.provider;

import com.zfettostudios.zfuctone.factory.ModelFactoryImpl;
import com.zfettostudios.zfuctone.factory.UtilFactoryImpl;

public abstract class FactoryProviderImpl extends FactoryProvider {
    protected static void internalInit() {
        utilFactory = new UtilFactoryImpl();
        modelFactory = new ModelFactoryImpl();
    }
}
