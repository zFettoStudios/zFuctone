package com.zfettostudios.zfuctone.module.placeholder;

import com.github.retrooper.packetevents.PacketEvents;

public class MinecraftServerPlaceholderModule extends ServerPlaceholderModuleImpl {
    @Override
    protected void onEnable() {
        register(config().serverVersion(), permission().serverVersionUse(), _ -> PacketEvents.getAPI().getServerManager().getVersion().getReleaseName());
        internalEnable();
    }
}
