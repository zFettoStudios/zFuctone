package com.zfettostudios.zfuctone.provider;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.factory.MinecraftPlatformPlayerFactory;

@UtilityClass
public class MinecraftFactoryProvider extends FactoryProviderImpl {
    public void init() {
        internalInit();
        playerFactory = new MinecraftPlatformPlayerFactory();
    }
}
