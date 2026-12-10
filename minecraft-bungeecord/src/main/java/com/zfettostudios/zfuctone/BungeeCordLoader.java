package com.zfettostudios.zfuctone;

import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.provider.MinecraftFactoryProvider;
import com.zfettostudios.zfuctone.provider.MinecraftPacketProvider;
import com.zfettostudios.zfuctone.resolver.ReflectionResolverImpl;
import com.zfettostudios.zfuctone.library.BungeeCordLibraryManager;
import com.zfettostudios.zfuctone.library.LibraryManager;
import io.github.retrooper.packetevents.bungee.factory.BungeePacketEventsBuilder;
import net.md_5.bungee.api.plugin.Plugin;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.logging.Level;

public class BungeeCordLoader extends Plugin {

    static {
        PlatformType.BUNGEECORD.setPlatformLoaderClass(BungeeCordLoader.class);
    }

    private ZFuctone zfuctone;
    private LibraryManager libraryManager;
    private boolean loaded;

    @Override
    public void onLoad() {
        try {
            MinecraftFactoryProvider.init();

            libraryManager = new BungeeCordLibraryManager(getDataPathInLoad());
            libraryManager.enable();

            MinecraftPacketProvider.set(BungeePacketEventsBuilder.build(this));
            MinecraftPacketProvider.load();

            loaded = true;
        } catch (RuntimeException | LinkageError e) {
            getLogger().log(Level.SEVERE, "Could not load the libraries, the plugin will not start", e);
        }
    }

    @Override
    public void onEnable() {
        if (!loaded) return;

        zfuctone = new BungeeCordZFuctone(this, new ReflectionResolverImpl(), PlatformType.BUNGEECORD, libraryManager);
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
