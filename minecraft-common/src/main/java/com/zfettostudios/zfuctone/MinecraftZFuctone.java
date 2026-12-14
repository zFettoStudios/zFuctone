package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.library.LibraryManager;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.module.placeholder.MinecraftServerPlaceholderModule;
import com.zfettostudios.zfuctone.module.placeholder.ServerPlaceholderModule;
import com.zfettostudios.zfuctone.platform.player.MinecraftSoundPlayer;
import com.zfettostudios.zfuctone.platform.player.SoundPlayer;
import com.zfettostudios.zfuctone.provider.MinecraftPacketProvider;
import com.zfettostudios.zfuctone.provider.MinecraftRenderProvider;
import com.zfettostudios.zfuctone.provider.RenderProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.annotation.NonNull;

public abstract class MinecraftZFuctone extends ZFuctoneImpl {
    public MinecraftZFuctone(ReflectionResolver reflectionResolver, PlatformType platformType, LibraryManager libraryManager) {
        MinecraftPacketProvider.init();

        super(reflectionResolver, platformType, libraryManager);
    }

    @Override
    public @NonNull ZFuctone disable() {
        super.disable();

        MinecraftPacketProvider.terminate();

        return this;
    }

    public abstract static class MinecraftBuilder extends ZFuctoneImpl.Builder {
        @Override
        protected RenderProvider buildRenderProvider() {
            return new MinecraftRenderProvider();
        }

        @Override
        protected ServerPlaceholderModule buildServerPlaceholderModule() {
            return new MinecraftServerPlaceholderModule();
        }

        @Override
        protected SoundPlayer buildSoundPlayer() {
            return new MinecraftSoundPlayer();
        }
    }
}