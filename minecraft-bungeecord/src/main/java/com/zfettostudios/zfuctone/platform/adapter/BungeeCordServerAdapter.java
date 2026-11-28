package com.zfettostudios.zfuctone.platform.adapter;

import net.md_5.bungee.api.ProxyServer;
import org.jspecify.annotations.NonNull;

public class BungeeCordServerAdapter implements PlatformServerAdapter {
    private final static double[] TPSEmpty = new double[0];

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
        return TPSEmpty;
    }

    @Override
    public boolean isPrimaryThread() {
        return true;
    }
}
