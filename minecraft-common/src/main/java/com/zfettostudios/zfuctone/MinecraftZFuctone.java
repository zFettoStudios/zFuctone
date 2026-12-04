package com.zfettostudios.zfuctone;

import com.github.retrooper.packetevents.PacketEvents;
import com.zfettostudios.zfuctone.library.LibraryManager;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.module.placeholder.MinecraftServerPlaceholderModule;
import com.zfettostudios.zfuctone.module.placeholder.ServerPlaceholderModule;
import com.zfettostudios.zfuctone.provider.MinecraftRenderProvider;
import com.zfettostudios.zfuctone.provider.RenderProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;

public abstract class MinecraftZFuctone extends ZFuctoneImpl {
    public MinecraftZFuctone(ReflectionResolver reflectionResolver, PlatformType platformType, LibraryManager libraryManager) {
        PacketEvents.getAPI().init();
        PacketEvents.getAPI().getSettings()
            .reEncodeByDefault(false)
            .checkForUpdates(false)
            .debug(false);

        super(reflectionResolver, platformType, libraryManager);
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
    }
}