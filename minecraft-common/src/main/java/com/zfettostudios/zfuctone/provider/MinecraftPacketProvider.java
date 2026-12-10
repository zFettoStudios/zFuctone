package com.zfettostudios.zfuctone.provider;

import lombok.Getter;
import lombok.experimental.UtilityClass;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.manager.server.ServerVersion;

@Getter
@UtilityClass
public class MinecraftPacketProvider {
    private static PacketEventsAPI<?> api;

    public static void init() {
        api.init();
        api.getSettings()
            .reEncodeByDefault(false)
            .checkForUpdates(false)
            .debug(false);
    }

    public static void load() {
        api.load();
    }

    public static void terminate() {
        api.terminate();
    }

    public static ServerVersion getServerVersion() {
        return api.getServerManager().getVersion();
    }

    public static void set(PacketEventsAPI<?> api) {
        PacketEvents.setAPI(api);
        MinecraftPacketProvider.api = api;
    }
}
