package com.zfettostudios.zfuctone.provider;

import lombok.Getter;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;

@Getter
public class MinecraftPacketProvider {
    private static MinecraftPacketProvider instance;

    private final PacketEventsAPI<?> api;

    public MinecraftPacketProvider(PacketEventsAPI<?> api) {
        this.api = api;
        PacketEvents.setAPI(api);
        api.load();
    }

    public void init() {
        PacketEvents.getAPI().init();
        PacketEvents.getAPI().getSettings()
            .reEncodeByDefault(false)
            .checkForUpdates(false)
            .debug(false);
    }

    public void terminate() {
        PacketEvents.getAPI().terminate();
    }

    public static MinecraftPacketProvider get() {
        return instance;
    }

    public static MinecraftPacketProvider set(PacketEventsAPI<?> api) {
        return instance = new  MinecraftPacketProvider(api);
    }
}
