package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.BungeeCordLoader;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.platform.registry.cloud.mapper.BungeeCordSenderMapper;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.bungee.BungeeCommandManager;
import org.incendo.cloud.execution.ExecutionCoordinator;

public class BungeeCordCommandRegistry extends CommandRegistryImpl {
    @Override
    protected CommandManager<PlatformPlayer> buildCommandManager() {
        return new BungeeCommandManager<>(ZFuctoneProvider.get().getLoader(BungeeCordLoader.class),
            ExecutionCoordinator.asyncCoordinator(), new BungeeCordSenderMapper());
    }
}
