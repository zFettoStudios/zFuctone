package com.zfettostudios.zfuctone.service;

import com.zfettostudios.zfuctone.model.lifecycle.Reloadable;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;
import java.util.UUID;

public interface PlatformPlayerService extends Reloadable {
    @Nullable
    PlatformUser getPlayer(@NonNull UUID uuid);

    @Nullable
    PlatformUser getPlayer(@NonNull String nickname);

    @NonNull List<PlatformUser> getPlayers();

    @NonNull List<PlatformUser> getPlayers(@NonNull PlatformUser... except);

    @NonNull List<PlatformUser> getPlayers(@NonNull Targets targets);

    @NonNull PlatformPlayerService addPlayer(@NonNull
                                             PlatformUser user);

    @NonNull PlatformPlayerService removePlayer(@NonNull UUID uuid);

    @NonNull PlatformPlayerService removePlayer(@NonNull String nickname);
}