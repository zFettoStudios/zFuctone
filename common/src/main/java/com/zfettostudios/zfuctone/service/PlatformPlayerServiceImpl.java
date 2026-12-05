package com.zfettostudios.zfuctone.service;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.ValueConstant;
import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.listener.PlatformPlayerServiceListener;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Predicate;

public class PlatformPlayerServiceImpl implements PlatformPlayerService {
    private final Map<UUID, PlatformPlayer> platformPlayers = new ConcurrentHashMap<>();
    private final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.builder(PlatformPlayerAdapter.class).get(ZFuctone::playerAdapter).build();
    private final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.builder(ListenerRegistry.class).get(ZFuctone::listenerRegistry).build();
    private final PlatformPlayerServiceListener listener = new PlatformPlayerServiceListener(this);

    @Override
    public @NonNull PlatformPlayerService enable() {
        listenerRegistry.get().register(PlatformPlayerService.class, listener);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService disable() {
        listenerRegistry.get().unregisterAll(PlatformPlayerService.class);
        return this;
    }

    @Override
    public @Nullable PlatformPlayer getPlatformPlayer(@NonNull UUID uuid) {
        return platformPlayers.get(uuid);
    }

    @Override
    public @Nullable PlatformPlayer getPlatformPlayer(@NonNull String nickname) {
        return platformPlayers.get(playerAdapter.get().getUUIDFromNickname(nickname));
    }

    @Override
    public @NonNull List<PlatformPlayer> getPlatformPlayers() {
        return new LinkedList<>(platformPlayers.values());
    }

    @Override
    public @NonNull PlatformPlayerService addPlatformPlayer(@NonNull PlatformPlayer platformPlayer) {
        platformPlayers.put(platformPlayer.uuid(), platformPlayer);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlatformPlayer(@NonNull UUID uuid) {
        platformPlayers.remove(uuid);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlatformPlayer(@NonNull String nickname) {
        platformPlayers.remove(playerAdapter.get().getUUIDFromNickname(nickname));
        return this;
    }

    @Override
    public @NonNull List<PlatformPlayer> getOnlinePlayers() {
        return List.copyOf(platformPlayers.values());
    }

    @Override
    public @NonNull PlatformPlayer[] getPlayers(@NonNull PlatformPlayer sender, @NonNull Range range) {
        return switch (range.type()) {
            case PROXY, SERVER -> platformPlayers.values().toArray(new PlatformPlayer[]{ZFuctoneProvider.get().logger()});
            case PLAYER -> new PlatformPlayer[]{sender, ZFuctoneProvider.get().logger()};

            case PERMISSION -> {
                String permission = range.value();
                if (permission == null || permission.isEmpty())
                    yield platformPlayers.values().toArray(new PlatformPlayer[]{ZFuctoneProvider.get().logger()});

                yield filterPlayers(player -> player.hasPermission(permission));
            }

            case WORLD_NAME -> {
                String worldName = range.value();
                if (worldName == null || worldName.isEmpty())
                    yield platformPlayers.values().toArray(new PlatformPlayer[]{ZFuctoneProvider.get().logger()});

                yield filterPlayers(player -> worldName.equals(player.getWorldName()));
            }

            case WORLD_TYPE -> {
                String worldType = range.value();
                if (worldType == null || worldType.isEmpty())
                    yield platformPlayers.values().toArray(new PlatformPlayer[]{ZFuctoneProvider.get().logger()});

                yield filterPlayers(player -> worldType.equals(player.getWorldEnvironment()));
            }

            case BLOCKS -> {
                int blocks = range.blocks();
                if (blocks <= 0) yield new PlatformPlayer[]{ZFuctoneProvider.get().logger()};

                yield filterPlayers(player -> checkDistance(sender, player, blocks));
            }
        };
    }

    private @NonNull PlatformPlayer[] filterPlayers(Predicate<PlatformPlayer> predicate) {
        List<PlatformPlayer> matched = new CopyOnWriteArrayList<>();

        for (PlatformPlayer player : platformPlayers.values())
            if (predicate.test(player)) matched.add(player);

        return matched.isEmpty() ? new PlatformPlayer[]{ZFuctoneProvider.get().logger()} :
            matched.toArray(new PlatformPlayer[]{ZFuctoneProvider.get().logger()});
    }

    private boolean checkDistance(@NonNull PlatformPlayer first, @NonNull PlatformPlayer second, int range) {
        double distance = playerAdapter.get().distance(first.getRawPlayer(), second.getRawPlayer());
        return distance != -1.0 && distance <= range;
    }

    @Override
    public @NonNull PlatformPlayerService reload() {
        return this;
    }
}
