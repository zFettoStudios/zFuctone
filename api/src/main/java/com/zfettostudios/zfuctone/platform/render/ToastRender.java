package com.zfettostudios.zfuctone.platform.render;

import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import org.jspecify.annotations.NonNull;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.model.value.destination.Toast;

public interface ToastRender {
    @NonNull ToastRender render(@NonNull PlatformPlayer recipient, @NonNull Component title,
                                @NonNull Component description, @NonNull Toast toast);
}
