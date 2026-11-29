package com.zfettostudios.zfuctone;

import com.github.retrooper.packetevents.PacketEvents;
import com.zfettostudios.zfuctone.model.constant.BuildConstant;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.provider.FactoryProviderImpl;
import com.zfettostudios.zfuctone.resolver.ReflectionResolverImpl;
import com.zfettostudios.zfuctone.library.BungeeCordLibraryManager;
import com.zfettostudios.zfuctone.library.LibraryManager;
import io.github.retrooper.packetevents.bungee.factory.BungeePacketEventsBuilder;
import net.md_5.bungee.api.plugin.Plugin;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.security.CodeSource;

public class BungeeCordLoader extends Plugin {
    private ZFuctone zfuctone;
    private LibraryManager libraryManager;

    @Override
    public void onLoad() {
        FactoryProviderImpl.init();

        libraryManager = new BungeeCordLibraryManager(getDataPathInLoad());
        libraryManager.enable();

        PacketEvents.setAPI(BungeePacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        zfuctone = new BungeeCordZFuctone(this, new ReflectionResolverImpl(), PlatformType.BUNGEECORD, libraryManager);
        zfuctone.enable();
    }

    @Override
    public void onDisable() {
        zfuctone.disable();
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
