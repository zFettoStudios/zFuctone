package com.zfettostudios.zfuctone.service;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.listener.PlatformPlayerServiceListener;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

public class PlatformPlayerServiceImpl implements PlatformPlayerService {
    private final Map<UUID, PlatformPlayer> onlinePlayers = new ConcurrentHashMap<>();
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
        return onlinePlayers.get(uuid);
    }

    @Override
    public @Nullable PlatformPlayer getPlatformPlayer(@NonNull String nickname) {
        return onlinePlayers.get(playerAdapter.get().getUUIDFromNickname(nickname));
    }

    @Override
    public @NonNull List<PlatformPlayer> getPlatformPlayers() {
        return new LinkedList<>(onlinePlayers.values());
    }

    @Override
    public @NonNull List<PlatformPlayer> getPlatformPlayers(@NonNull PlatformPlayer... except) {
        Set<PlatformPlayer> excluded = except.length == 0 ? Set.of() : Set.of(except);
        List<PlatformPlayer> players = new ArrayList<>(onlinePlayers.size());

        for (PlatformPlayer player : onlinePlayers.values())
            if (player != null && !excluded.contains(player)) players.add(player);

        return players;
    }

    @Override
    public @NonNull PlatformPlayerService addPlatformPlayer(@NonNull PlatformPlayer platformPlayer) {
        onlinePlayers.put(platformPlayer.uuid(), platformPlayer);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlatformPlayer(@NonNull UUID uuid) {
        onlinePlayers.remove(uuid);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlatformPlayer(@NonNull String nickname) {
        onlinePlayers.remove(playerAdapter.get().getUUIDFromNickname(nickname));
        return this;
    }

    @Override
    public @NonNull PlatformPlayer[] getPlayers(@NonNull PlatformPlayer sender, @NonNull Range range) {
        PlatformPlayer console = ZFuctoneProvider.get().logger();

        return switch (range.type()) {
            case PROXY, SERVER -> withConsoleFirst(console, onlinePlayers.values());

            case PLAYER -> sender.equals(console)
                ? new PlatformPlayer[]{console}
                : new PlatformPlayer[]{console, sender};

            case PERMISSION -> {
                String permission = range.value();
                if (permission == null || permission.isEmpty())
                    yield withConsoleFirst(console, onlinePlayers.values());

                yield filterPlayers(console, player -> player.hasPermission(permission));
            }

            case WORLD_NAME -> {
                String worldName = range.value();
                if (worldName == null || worldName.isEmpty())
                    yield withConsoleFirst(console, onlinePlayers.values());

                yield filterPlayers(console, player -> worldName.equals(player.getWorldName()));
            }

            case WORLD_TYPE -> {
                String worldType = range.value();
                if (worldType == null || worldType.isEmpty())
                    yield withConsoleFirst(console, onlinePlayers.values());

                yield filterPlayers(console, player -> worldType.equals(player.getWorldEnvironment()));
            }

            case BLOCKS -> {
                int blocks = range.blocks();
                if (blocks <= 0) yield new PlatformPlayer[]{console};

                yield filterPlayers(console, player -> checkDistance(sender, player, blocks));
            }
        };
    }

    private PlatformPlayer[] filterPlayers(PlatformPlayer console, Predicate<PlatformPlayer> predicate) {
        List<PlatformPlayer> matched = new CopyOnWriteArrayList<>();

        for (PlatformPlayer player : onlinePlayers.values())
            if (predicate.test(player)) matched.add(player);

        return withConsoleFirst(console, matched);
    }

    private PlatformPlayer[] withConsoleFirst(PlatformPlayer console, Collection<PlatformPlayer> players) {
        PlatformPlayer[] result = new PlatformPlayer[players.size() + 1];
        result[0] = console;

        int index = 1;
        for (PlatformPlayer player : players) result[index++] = player;

        return result;
    }

    private boolean checkDistance(PlatformPlayer first, PlatformPlayer second, int range) {
        double distance = playerAdapter.get().distance(first.getRawPlayer(), second.getRawPlayer());
        return distance != -1.0 && distance <= range;
    }

    @Override
    public @NonNull PlatformPlayerService reload() {
        return this;
    }
}
