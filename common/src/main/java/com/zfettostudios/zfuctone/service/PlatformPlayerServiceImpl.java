package com.zfettostudios.zfuctone.service;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.value.range.Range;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.service.listener.PlatformPlayerServiceListener;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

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
    private final Map<UUID, PlatformUser> onlinePlayers = new ConcurrentHashMap<>();
    private final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.build(PlatformPlayerAdapter.class, ZFuctone::playerAdapter);
    private final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.build(ListenerRegistry.class, ZFuctone::listenerRegistry);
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
    public @Nullable PlatformUser getPlayer(@NonNull UUID uuid) {
        return onlinePlayers.get(uuid);
    }

    @Override
    public @Nullable PlatformUser getPlayer(@NonNull String nickname) {
        return onlinePlayers.get(playerAdapter.get().getUUIDFromNickname(nickname));
    }

    @Override
    public @NonNull List<PlatformUser> getPlayers() {
        return new LinkedList<>(onlinePlayers.values());
    }

    @Override
    public @NonNull List<PlatformUser> getPlayers(@NonNull PlatformUser... except) {
        Set<PlatformUser> excluded = except.length == 0 ? Set.of() : Set.of(except);
        List<PlatformUser> players = new ArrayList<>(onlinePlayers.size());

        for (PlatformUser player : onlinePlayers.values())
            if (player != null && !excluded.contains(player)) players.add(player);

        return players;
    }

    @Override
    public @NonNull PlatformPlayerService addPlayer(@NonNull
                                                    PlatformUser user) {
        onlinePlayers.put(user.uuid(), user);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlayer(@NonNull UUID uuid) {
        onlinePlayers.remove(uuid);
        return this;
    }

    @Override
    public @NonNull PlatformPlayerService removePlayer(@NonNull String nickname) {
        onlinePlayers.remove(playerAdapter.get().getUUIDFromNickname(nickname));
        return this;
    }

    @Override
    public @NonNull PlatformUser[] getPlayers(@NonNull
                                              PlatformUser sender, @NonNull Range range) {
        PlatformUser console = ZFuctoneProvider.get().console();

        return switch (range.type()) {
            case PROXY, SERVER -> withConsoleFirst(console, onlinePlayers.values());

            case PLAYER -> sender.equals(console)
                ? new PlatformUser[]{console}
                : new PlatformUser[]{console, sender};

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
                if (blocks <= 0) yield new PlatformUser[]{console};

                yield filterPlayers(console, player -> checkDistance(sender, player, blocks));
            }
        };
    }

    private PlatformUser[] filterPlayers(PlatformUser console, Predicate<PlatformUser> predicate) {
        List<PlatformUser> matched = new CopyOnWriteArrayList<>();

        for (PlatformUser player : onlinePlayers.values())
            if (predicate.test(player)) matched.add(player);

        return withConsoleFirst(console, matched);
    }

    private PlatformUser[] withConsoleFirst(PlatformUser console, Collection<PlatformUser> players) {
        PlatformUser[] result = new PlatformUser[players.size() + 1];
        result[0] = console;

        int index = 1;
        for (PlatformUser player : players) result[index++] = player;

        return result;
    }

    private boolean checkDistance(PlatformUser first, PlatformUser second, int range) {
        double distance = playerAdapter.get().distance(first.getRawPlayer(), second.getRawPlayer());
        return distance != -1.0 && distance <= range;
    }

    @Override
    public @NonNull PlatformPlayerService reload() {
        return this;
    }
}
