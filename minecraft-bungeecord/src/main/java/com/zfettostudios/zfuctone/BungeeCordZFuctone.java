package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.exception.InvalidTypeException;
import com.zfettostudios.zfuctone.listener.BungeeCordListener;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPiModuleEmpty;
import com.zfettostudios.zfuctone.platform.adapter.BungeeCordPlayerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.BungeeCordServerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.PlatformServerAdapter;
import com.zfettostudios.zfuctone.platform.registry.BungeeCordCommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.BungeeCordPermissionRegistry;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.library.LibraryManager;
import net.md_5.bungee.api.plugin.PluginManager;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class BungeeCordZFuctone extends MinecraftZFuctone {
    private final BungeeCordLoader loader;
    private final PluginManager pm;

    public BungeeCordZFuctone(BungeeCordLoader loader, ReflectionResolver reflectionResolver,
                              PlatformType platformType, LibraryManager libraryManager) {
        super(reflectionResolver, platformType, libraryManager);

        this.loader = loader;
        pm = loader.getProxy().getPluginManager();
    }

    @Override
    public @NonNull <L> L getLoader(Class<L> loaderClass) {
        if (loaderClass.isInstance(loader)) return loaderClass.cast(loader);

        throw new InvalidTypeException(loaderClass);
    }

    @Override
    public @NonNull Object getLoader() {
        return loader;
    }

    @Override
    protected Path getDataPath() {
        return loader.getDataFolder().toPath();
    }

    @Override
    protected void registerListeners() {
        pm.registerListener(loader, new BungeeCordListener());
    }

    @Override
    protected void unregisterListeners() {
        pm.unregisterListeners(loader);
    }

    @Override
    protected void registerTaskScheduler() {
        loader.getProxy().getScheduler().schedule(loader, taskScheduler::onTick,
            0L, 50L, TimeUnit.MILLISECONDS);
    }

    @Override
    protected Builder builder() {
        return new BuilderImpl();
    }

    private static class BuilderImpl extends MinecraftBuilder {
        @Override
        protected PermissionRegistry buildPermissionRegistry() {
            return new BungeeCordPermissionRegistry();
        }

        @Override
        protected PlatformPlayerAdapter buildPlayerAdapter() {
            return new BungeeCordPlayerAdapter();
        }

        @Override
        protected PlatformServerAdapter buildServerAdapter() {
            return new BungeeCordServerAdapter();
        }

        @Override
        protected PlaceholderAPIModule buildPlaceholderAPIModule() {
            return new PlaceholderAPiModuleEmpty();
        }

        @Override
        protected CommandRegistry buildCommandRegistry() {
            return new BungeeCordCommandRegistry();
        }
    }
}
