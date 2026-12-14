package com.zfettostudios.zfuctone.service;

import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.model.value.Range;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;
import java.util.UUID;

public interface PlatformPlayerService extends Reloadable<PlatformPlayerService> {
    @Nullable PlatformPlayer getPlayer(@NonNull UUID uuid);

    @Nullable PlatformPlayer getPlayer(@NonNull String nickname);

    @NonNull List<PlatformPlayer> getPlayers();

    @NonNull List<PlatformPlayer> getPlayers(@NonNull PlatformPlayer... except);

    @NonNull PlatformPlayerService addPlayer(@NonNull PlatformPlayer platformPlayer);

    @NonNull PlatformPlayerService removePlayer(@NonNull UUID uuid);

    @NonNull PlatformPlayerService removePlayer(@NonNull String nickname);

    @NonNull PlatformPlayer[] getPlayers(@NonNull PlatformPlayer sender, @NonNull Range range);
}