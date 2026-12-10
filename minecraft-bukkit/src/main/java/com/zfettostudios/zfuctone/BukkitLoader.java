package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.library.BukkitLibraryManager;
import com.zfettostudios.zfuctone.library.LibraryManager;
import com.zfettostudios.zfuctone.provider.MinecraftFactoryProvider;
import com.zfettostudios.zfuctone.provider.MinecraftPacketProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.resolver.ReflectionResolverImpl;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.logging.Level;

public class BukkitLoader extends JavaPlugin {

    static {
        PlatformType.BUKKIT.setPlatformLoaderClass(BukkitLoader.class);
        PlatformType.FOLIA.setPlatformLoaderClass(BukkitLoader.class);
        PlatformType.PAPER.setPlatformLoaderClass(BukkitLoader.class);
    }

    private ZFuctone zfuctone;
    private final ReflectionResolver reflectionResolver = new ReflectionResolverImpl();
    private final PlatformType platformType = detectPlatformType();
    private LibraryManager libraryManager;
    private boolean loaded;

    @Override
    public void onLoad() {
        try {
            MinecraftFactoryProvider.init();

            libraryManager = new BukkitLibraryManager(getDataPathInLoad(), platformType);
            libraryManager.enable();

            MinecraftPacketProvider.set(SpigotPacketEventsBuilder.build(this));
            MinecraftPacketProvider.load();

            loaded = true;
        } catch (RuntimeException | LinkageError e) {
            getLogger().log(Level.SEVERE, "Could not load the libraries, the plugin will be disabled", e);
        }
    }

    @Override
    public void onEnable() {
        if (!loaded) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        zfuctone = new BukkitZFuctone(this, reflectionResolver, platformType, libraryManager);
        zfuctone.enable();
    }

    @Override
    public void onDisable() {
        if (zfuctone != null) {
            zfuctone.disable();
        } else if (libraryManager != null) {
            libraryManager.disable();
        }
    }

    private PlatformType detectPlatformType() {
        if (reflectionResolver.hasClass("io.papermc.paper.threadedregions.RegionizedServer")) return PlatformType.FOLIA;
        if (reflectionResolver.hasClass("io.papermc.paper.ServerBuildInfo") ||
            reflectionResolver.hasClass("com.destroystokyo.paper.ParticleBuilder")) return PlatformType.PAPER;

        return PlatformType.BUKKIT;
    }

    private Path getDataPathInLoad() {
        try {
            CodeSource codeSource = getClass().getProtectionDomain().getCodeSource();
            if (codeSource == null || codeSource.getLocation() == null)
                throw new IllegalStateException("Could not determine CodeSource for " + getClass().getName());

            return Path.of(codeSource.getLocation().toURI()).getParent().resolve(BuildConstant.PROJECT_NAME);
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid JAR location URI for " + getClass().getName(), e);
        }
    }
}
