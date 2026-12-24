package com.zfettostudios.zfuctone.platform.registry;

import com.zfettostudios.zfuctone.model.event.Event;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

public interface ListenerRegistry {
    @NonNull ListenerRegistry register(@NonNull Class<?> moduleClass, @NonNull Object listener);

    @NonNull ListenerRegistry unregisterAll(@NonNull Class<?> moduleClass);
    @NonNull ListenerRegistry unregisterAll();

    @NonNull <T extends Event> boolean run(@NonNull Class<T> eventClass, @NonNull T event);

    @NonNull Map<Class<Event>, Map<Event.Priority, Set<Method>>> getListeners();
}