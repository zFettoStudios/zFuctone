package com.zfettostudios.zfuctone.module;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.constant.type.LifecycleType;
import com.zfettostudios.zfuctone.model.event.lifecycle.ModuleLifecycleEvent;
import com.zfettostudios.zfuctone.platform.registry.ListenerRegistry;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;

public abstract class SimpleModule implements Module {
    protected static final LazyInstance<ListenerRegistry> listenerRegistry = LazyInstance.build(ListenerRegistry.class,
        ZFuctone::listenerRegistry);

    @Override
    public boolean isEnable() {
        return config().enable();
    }

    @Override
    public boolean isDisable() {
        return !isEnable();
    }

    @Override
    public @NonNull SimpleModule enable() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.ENABLE));

        onEnable();

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.ENABLE));

        return this;
    }

    @Override
    public @NonNull SimpleModule disable() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.DISABLE));

        onDisable();

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.DISABLE));

        return this;
    }

    @Override
    public @NonNull SimpleModule reload() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.RELOAD));

        onReload();

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.RELOAD));

        return this;
    }

    protected void onEnable() {
    }
    protected void onDisable() {
    }
    protected void onReload() {
        onDisable();
        if (isEnable()) onEnable();
    }
}