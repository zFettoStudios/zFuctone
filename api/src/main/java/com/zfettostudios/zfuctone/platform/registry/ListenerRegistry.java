package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.annotation.NonNull;

public interface ListenerRegistry {
    @NonNull ListenerRegistry register(@NonNull Class<?> moduleClass, @NonNull Object listener);

    @NonNull ListenerRegistry unregisterAll(@NonNull Class<?> moduleClass);
    @NonNull ListenerRegistry unregisterAll();

    @NonNull <T extends Event<T>> ListenerRegistry run(@NonNull Class<T> eventClass, @NonNull T event);
}