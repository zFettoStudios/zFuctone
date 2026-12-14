package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.exception.InvalidTypeException;
import com.zfettostudios.zfuctone.listener.BukkitListener;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.BukkitPlaceholderAPIModule;
import com.zfettostudios.zfuctone.module.integration.placeholderapi.PlaceholderAPIModule;
import com.zfettostudios.zfuctone.platform.adapter.BukkitPlayerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.BukkitServerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.adapter.PlatformServerAdapter;
import com.zfettostudios.zfuctone.platform.registry.BukkitCommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.BukkitPermissionRegistry;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.library.LibraryManager;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.nio.file.Path;

public class BukkitZFuctone extends MinecraftZFuctone {
    private final BukkitLoader loader;
    private final PluginManager pm = Bukkit.getPluginManager();

    public BukkitZFuctone(BukkitLoader loader, ReflectionResolver reflectionResolver,
                          PlatformType platformType, LibraryManager libraryManager) {
        this.loader = loader;
        super(reflectionResolver, platformType, libraryManager);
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
        pm.registerEvents(new BukkitListener(), loader);
    }

    @Override
    protected void unregisterListeners() {
        HandlerList.unregisterAll(loader);
    }

    @Override
    protected void registerTaskScheduler() {
        Bukkit.getScheduler().runTaskTimer(loader, taskScheduler::onTick, 0L, 1L);
    }

    @Override
    protected Builder builder() {
        return new BuilderImpl();
    }

    private static class BuilderImpl extends MinecraftBuilder {
        @Override
        protected PermissionRegistry buildPermissionRegistry() {
            return new BukkitPermissionRegistry();
        }

        @Override
        protected PlatformPlayerAdapter buildPlayerAdapter() {
            return new BukkitPlayerAdapter();
        }

        @Override
        protected PlatformServerAdapter buildServerAdapter() {
            return new BukkitServerAdapter();
        }

        @Override
        protected PlaceholderAPIModule buildPlaceholderAPIModule() {
            return new BukkitPlaceholderAPIModule();
        }

        @Override
        protected CommandRegistry buildCommandRegistry() {
            return new BukkitCommandRegistry();
        }
    }
}
