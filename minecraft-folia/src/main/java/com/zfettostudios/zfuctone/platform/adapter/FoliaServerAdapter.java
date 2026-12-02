package com.zfettostudios.zfuctone.platform.adapter;

import lombok.experimental.UtilityClass;

import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@UtilityClass
public class FoliaServerAdapter {
    private final LazyInstance<JavaPlugin> plugin = LazyInstance.builder(JavaPlugin.class).get(zfuctone -> zfuctone.getLoader(JavaPlugin.class)).build();

    public void runTask(Runnable task) {
        Bukkit.getGlobalRegionScheduler().run(plugin.get(), _ -> task.run());
    }
}
