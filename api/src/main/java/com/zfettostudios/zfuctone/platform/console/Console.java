package com.zfettostudios.zfuctone.platform.console;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface Console extends PlatformPlayer {
    @NonNull Console logEnabling();
    @NonNull Console logEnabled();

    @NonNull Console logDisabling();
    @NonNull Console logDisabled();

    @NonNull Console logReloading();
    @NonNull Console logReloaded();

    @NonNull Console logDescription();

    @NonNull Console warn(@NonNull String format, @NonNull Object... arguments);
    @NonNull Console warn(@NonNull String message);
    @NonNull Console warn(@NonNull Component component);

    @NonNull Console info(@NonNull String format, @NonNull Object... arguments);
    @NonNull Console info(@NonNull String message);
    @NonNull Console info(@NonNull Component message);

    @NonNull Console debug(@NonNull String format, @NonNull Object... arguments);
    @NonNull Console debug(@NonNull String message);
    @NonNull Console debug(@NonNull Component message);
}