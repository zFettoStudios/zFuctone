package com.zfettostudios.zfuctone.platform.adapter;

import com.velocitypowered.api.proxy.ProxyServer;
import com.zfettostudios.zfuctone.VelocityLoader;
import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;

public class VelocityServerAdapter implements PlatformServerAdapter {
    private final LazyInstance<ProxyServer> server = LazyInstance.builder(ProxyServer.class).get(zfuctone -> zfuctone.getLoader(VelocityLoader.class).getServer()).build();

    @Override
    public boolean isProjectExists(@NonNull String name) {
        return server.get().getPluginManager().getPlugin(name).isPresent();
    }

    @Override
    public @NonNull PlatformServerAdapter runTask(@NonNull Runnable task) {
        task.run();
        return this;
    }

    @Override
    public int getPlayersOnline() {
        return server.get().getPlayerCount();
    }

    @Override
    public int getPlayersMax() {
        return server.get().getConfiguration().getShowMaxPlayers();
    }

    @Override
    public double[] getTPS() {
        return ValueConstant.TPS_EMPTY;
    }

    @Override
    public boolean isPrimaryThread() {
        return true;
    }

    @Override
    public @NonNull PlatformServerAdapter consoleExecuteCommand(@NonNull String command) {
        return null;
    }
}
