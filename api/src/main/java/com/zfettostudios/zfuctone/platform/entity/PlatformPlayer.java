package com.zfettostudios.zfuctone.platform.entity;

import com.github.retrooper.packetevents.protocol.player.User;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public interface PlatformPlayer extends Audience {

    static @Nullable PlatformPlayer build(@NonNull UUID uuid) {
        return FactoryProvider.playerFactory().build(uuid);
    }

    static @Nullable PlatformPlayer build(@NonNull Object rawPlayer) {
        return FactoryProvider.playerFactory().build(rawPlayer);
    }

    @NonNull <T> T getRawPlayer(@NonNull Class<T> type);

    @NonNull Object getRawPlayer();

    @NonNull UUID uuid();

    @NonNull String getNickname();

    @NonNull String getDisplayNickname();

    @NonNull String getLocale();

    @NonNull String getIP();

    int getProtocolVersion();

    @NonNull String getVersion();

    @NonNull String getDisplayVersion();

    @NonNull PlayerEdition getEdition();

    @NonNull String getDisplayEdition();

    @NonNull User user();

    boolean isOperator();

    boolean isSneaking();

    boolean isDead();

    boolean isOnline();

    int getPing();

    boolean hasPermission(@NonNull String permission);

    @NonNull PlayerGameMode getGamemode();

    @NonNull String getWorldName();

    @NonNull String getWorldEnvironment();

    @NonNull PlatformPlayer setDisplayNickname(@NonNull String displayNickname);

    @NonNull PlatformPlayer dispatchMessage(@NonNull Component message);

    @NonNull PlatformPlayer executeCommand(@NonNull String command);
    @NonNull PlatformPlayer executeProxyCommand(@NonNull String command);

    @NonNull PlatformPlayer kick(@NonNull Component reason);

    boolean isPlayer();
    boolean isConsole();
}