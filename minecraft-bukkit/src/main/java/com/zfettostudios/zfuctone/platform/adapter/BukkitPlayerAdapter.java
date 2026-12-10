package com.zfettostudios.zfuctone.platform.adapter;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import com.zfettostudios.zfuctone.model.constant.type.PlatformType;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class BukkitPlayerAdapter implements PlatformPlayerAdapter {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class).get(ZFuctone::taskScheduler).build();
    private final LazyInstance<PlatformType> platformType = LazyInstance.builder(PlatformType.class).get(ZFuctone::getPlatformType).build();

    @Override
    public @Nullable <T> T getPlatformPlayer(@NonNull UUID uuid, @NonNull Class<T> target) {
        return target.cast(Bukkit.getPlayer(uuid));
    }

    @Override
    public @Nullable Object getPlatformPlayer(@NonNull UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public @Nullable Object getOfflinePlayer(@NonNull UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }

    @Override
    public boolean isPlatformPlayer(Object platformPlayer) {
        return platformPlayer instanceof Player;
    }

    @Override
    public @Nullable UUID getUUIDFromNickname(@NonNull String nickname) {
        Player player = Bukkit.getPlayerExact(nickname);
        return player != null ? player.getUniqueId() : null;
    }

    @Override
    public @NonNull PlatformPlayerAdapter executeCommand(@NonNull Object platformPlayer, @NonNull String command) {
        Player player = getPlayerFrom(platformPlayer);
        if (player != null) player.performCommand(command);

        return this;
    }

    @Override
    public @NonNull PlatformPlayerAdapter executeProxyCommand(@NonNull Object platformPlayer, @NonNull String command) {
        return this;
    }

    @Override
    public @NonNull String getNickname(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player != null) return player.getName();

        OfflinePlayer offlinePlayer = getOfflinePlayerFrom(platformPlayer);
        if (offlinePlayer == null) return "";

        String name = offlinePlayer.getName();
        if (name != null) return name;

        return "";
    }

    @Override
    public @Nullable UUID getUUID(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return null;

        return player.getUniqueId();
    }

    @Override
    public @NonNull String getLocale(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return "";

        return player.getLocale();
    }

    @Override
    public boolean isOperator(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player != null) return player.isOp();

        OfflinePlayer offlinePlayer = getOfflinePlayerFrom(platformPlayer);
        if (offlinePlayer == null) return false;

        return offlinePlayer.isOp();
    }

    @Override
    public boolean isSneaking(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return false;

        return player.isSneaking();
    }

    @Override
    public boolean isDead(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return false;

        return player.isDead();
    }

    @Override
    public boolean isOnline(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player != null) return player.isOnline();

        OfflinePlayer offlinePlayer =  getOfflinePlayerFrom(platformPlayer);
        if (offlinePlayer != null) return offlinePlayer.isOnline();

        return false;
    }

    @Override
    public boolean hasPermission(@NonNull Object platformPlayer, @NonNull String permission) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return false;

        return player.hasPermission(permission);
    }

    @Override
    public @NonNull PlayerGameMode getGamemode(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return PlayerGameMode.UNKNOWN;

        return switch (player.getGameMode()) {
            case CREATIVE -> PlayerGameMode.CREATIVE;
            case SURVIVAL -> PlayerGameMode.SURVIVAL;
            case ADVENTURE -> PlayerGameMode.ADVENTURE;
            case SPECTATOR -> PlayerGameMode.SPECTATOR;
        };
    }

    @Override
    public @NonNull String getWorldName(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) {
            return taskScheduler.get().runSync(() -> {
                World world = getWorldFromOfflinePlayer(platformPlayer);
                if (world == null) return "";

                return world.getName();
            }).join();
        }

        if (platformType.get() == PlatformType.FOLIA) return FoliaPlayerAdapter.getWorldName(player);
        return taskScheduler.get().runSync(() -> player.getWorld().getName()).join();
    }

    @Override
    public @NonNull String getWorldEnvironment(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) {
            return taskScheduler.get().runSync(() -> {
                World world = getWorldFromOfflinePlayer(platformPlayer);
                if (world == null) return "";

                return world.getEnvironment().name();
            }).join();
        }

        if (platformType.get() == PlatformType.FOLIA) return FoliaPlayerAdapter.getWorldEnvironment(player);
        return taskScheduler.get().runSync(() -> player.getWorld().getEnvironment().name()).join();
    }

    private World getWorldFromOfflinePlayer(Object platformPlayer) {
        OfflinePlayer offlinePlayer = getOfflinePlayerFrom(platformPlayer);
        if (offlinePlayer == null) return null;

        Location location = offlinePlayer.getLocation();
        if (location == null) return null;

        return location.getWorld();
    }

    @Override
    public double distance(@NonNull Object first, @NonNull Object second) {
        if (first.equals(second)) return 0.0;

        Player firstPlayer = getPlayerFrom(first);
        if (firstPlayer == null) return -1.0;

        Player secondPlayer = getPlayerFrom(second);
        if (secondPlayer == null) return -1.0;

        return taskScheduler.get().runSync(() -> {
            World world = firstPlayer.getLocation().getWorld();
            if (world == null) return -1.0;
            if (!world.equals(secondPlayer.getLocation().getWorld())) return -1.0;

            return firstPlayer.getLocation().distance(secondPlayer.getLocation());
        }).join();
    }

    @Override
    public int getEntityId(@NonNull Object platformPlayer) {
        Player player = getPlayerFrom(platformPlayer);
        if (player == null) return 0;

        return player.getEntityId();
    }

    @Override
    public @NonNull PlatformPlayerAdapter setOperator(@NonNull Object platformPlayer, boolean operator) {
        return null;
    }

    private @Nullable Player getPlayerFrom(Object object) {
        if (object instanceof Player player) return player;
        return null;
    }

    private @Nullable OfflinePlayer getOfflinePlayerFrom(Object object) {
        if (object instanceof OfflinePlayer player) return player;
        return null;
    }
}
