package com.zfettostudios.zfuctone.platform.adapter;

import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public class BungeeCordPlayerAdapter implements PlatformPlayerAdapter {
    @Override
    public @Nullable <T> T getPlatformPlayer(@NonNull UUID uuid, @NonNull Class<T> target) {
        return target.cast(ProxyServer.getInstance().getPlayer(uuid));
    }

    @Override
    public @Nullable Object getPlatformPlayer(@NonNull UUID uuid) {
        return ProxyServer.getInstance().getPlayer(uuid);
    }

    @Override
    public @Nullable Object getOfflinePlayer(@NonNull UUID uuid) {
        return null;
    }

    @Override
    public boolean isPlatformPlayer(Object platformPlayer) {
        return platformPlayer instanceof ProxiedPlayer;
    }

    @Override
    public @Nullable UUID getUUIDFromNickname(@NonNull String nickname) {
        ProxiedPlayer player = ProxyServer.getInstance().getPlayer(nickname);
        if (player == null) return null;

        return player.getUniqueId();
    }

    @Override
    public @NonNull PlatformPlayerAdapter executeCommand(@NonNull Object platformPlayer, @NonNull String command) {
        ProxiedPlayer player = getPlayerFrom(platformPlayer);
        if (player != null) ProxyServer.getInstance().getPluginManager().dispatchCommand(player, command);

        return this;
    }

    @Override
    public @NonNull PlatformPlayerAdapter executeProxyCommand(@NonNull Object platformPlayer, @NonNull String command) {
        return this;
    }

    @Override
    public @NonNull String getNickname(@NonNull Object platformPlayer) {
        ProxiedPlayer player = getPlayerFrom(platformPlayer);
        if (player == null) return "";

        return player.getName();
    }

    @Override
    public @Nullable UUID getUUID(@NonNull Object platformPlayer) {
        ProxiedPlayer player = getPlayerFrom(platformPlayer);
        if (player == null) return null;

        return player.getUniqueId();
    }

    @Override
    public @NonNull String getLocale(@NonNull Object platformPlayer) {
        ProxiedPlayer player = getPlayerFrom(platformPlayer);
        if (player == null) return "";

        return player.getLocale().getLanguage().toLowerCase().replace("-", "_");
    }

    @Override
    public boolean isOperator(@NonNull Object platformPlayer) {
        return false;
    }

    @Override
    public boolean isSneaking(@NonNull Object platformPlayer) {
        return false;
    }

    @Override
    public boolean isDead(@NonNull Object platformPlayer) {
        return false;
    }

    @Override
    public boolean isOnline(@NonNull Object platformPlayer) {
        return true;
    }

    @Override
    public boolean hasPermission(@NonNull Object platformPlayer, @NonNull String permission) {
        ProxiedPlayer player = getPlayerFrom(platformPlayer);
        if (player == null) return false;

        return player.hasPermission(permission);
    }

    @Override
    public @NonNull PlayerGameMode getGamemode(@NonNull Object platformPlayer) {
        return PlayerGameMode.UNKNOWN;
    }

    @Override
    public @NonNull String getWorldName(@NonNull Object platformPlayer) {
        return "";
    }

    @Override
    public @NonNull String getWorldEnvironment(@NonNull Object platformPlayer) {
        return "";
    }

    @Override
    public double distance(@NonNull Object first, @NonNull Object second) {
        return -1;
    }

    @Override
    public int getEntityId(@NonNull Object platformPlayer) {
        return 0;
    }

    @Override
    public @NonNull PlatformPlayerAdapter setOperator(@NonNull Object platformPlayer, boolean operator) {
        return null;
    }

    private ProxiedPlayer getPlayerFrom(Object object) {
        if (object instanceof ProxiedPlayer player) return player;
        return null;
    }
}
