package com.zfettostudios.zfuctone.platform.adapter;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

public class BukkitServerAdapter implements PlatformServerAdapter {
    private final LazyInstance<JavaPlugin> plugin = LazyInstance.build(zfuctone -> zfuctone.getLoader(JavaPlugin.class));
    private final LazyInstance<PlatformType> platformType = LazyInstance.build(ZFuctone::getPlatformType);

    @Override
    public boolean isProjectExists(@NonNull String name) {
        return Bukkit.getPluginManager().getPlugin(name) != null;
    }

    @Override
    public @NonNull PlatformServerAdapter runTask(@NonNull Runnable task) {
        if (isPrimaryThread()) task.run();
        else {
            if (platformType.get() == PlatformType.FOLIA) FoliaServerAdapter.runTask(task);
            else Bukkit.getScheduler().runTask(plugin.get(), task);
        }

        return this;
    }

    @Override
    public int getPlayersOnline() {
        return Bukkit.getOnlinePlayers().size();
    }

    @Override
    public int getPlayersMax() {
        return Bukkit.getMaxPlayers();
    }

    @Override
    public double[] getTPS() {
        if (platformType.get() == PlatformType.BUKKIT) return ValueConstant.TPS_EMPTY;
        return PaperServerAdapter.getTPS();
    }

    @Override
    public boolean isPrimaryThread() {
        return Bukkit.isPrimaryThread();
    }
}
