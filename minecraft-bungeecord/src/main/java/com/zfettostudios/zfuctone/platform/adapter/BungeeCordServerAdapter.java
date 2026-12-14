package com.zfettostudios.zfuctone.platform.adapter;

import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import net.md_5.bungee.api.ProxyServer;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class BungeeCordServerAdapter implements PlatformServerAdapter {
    @Override
    public boolean isProjectExists(@NonNull String name) {
        return ProxyServer.getInstance().getPluginManager().getPlugin(name) != null;
    }

    @Override
    public @NonNull PlatformServerAdapter runTask(@NonNull Runnable task) {
        task.run();
        return this;
    }

    @Override
    public int getPlayersOnline() {
        return ProxyServer.getInstance().getOnlineCount();
    }

    @Override
    public int getPlayersMax() {
        return ProxyServer.getInstance().getConfig().getPlayerLimit();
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
