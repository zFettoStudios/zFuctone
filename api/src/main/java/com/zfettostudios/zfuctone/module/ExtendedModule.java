package com.zfettostudios.zfuctone.module;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.constant.type.EventType;
import com.zfettostudios.zfuctone.model.constant.type.LifecycleType;
import com.zfettostudios.zfuctone.model.event.lifecycle.ModuleLifecycleEvent;
import com.zfettostudios.zfuctone.platform.registry.CommandRegistry;
import com.zfettostudios.zfuctone.platform.registry.PermissionRegistry;
import com.zfettostudios.zfuctone.platform.registry.PlaceholderRegistry;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;

public abstract class ExtendedModule extends SimpleModule {
    protected static final LazyInstance<PermissionRegistry> permissionRegistry = LazyInstance.build(PermissionRegistry.class,
        ZFuctone::permissionRegistry);
    protected static final LazyInstance<PlaceholderRegistry> placeholderRegistry = LazyInstance.build(PlaceholderRegistry.class,
        ZFuctone::placeholderRegistry);
    protected static final LazyInstance<CommandRegistry> commandRegistry = LazyInstance.build(CommandRegistry.class,
        ZFuctone::commandRegistry);

    @Override
    public @NonNull ExtendedModule enable() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.ENABLE));

        if (isEnable()) {
            onEnable();

            registerAll();
            registerListeners();
        }

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.ENABLE));

        return this;
    }

    @Override
    public @NonNull ExtendedModule disable() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.DISABLE));

        onDisable();

        unregisterAll();
        unregisterListeners();

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.DISABLE));

        return this;
    }

    @Override
    public @NonNull ExtendedModule reload() {
        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.START, LifecycleType.RELOAD));
        unregisterAll();

        onReload();

        if (isEnable()) registerAll();

        listenerRegistry.get().run(ModuleLifecycleEvent.class,
            new ModuleLifecycleEvent(this, EventType.END, LifecycleType.RELOAD));

        return this;
    }

    private void registerAll() {
        registerPermissions();
        registerPlaceholders();
        registerCommands();
    }

    private void unregisterAll() {
        unregisterPermissions();
        unregisterPlaceholders();
        unregisterCommands();
    }

    protected void registerPermissions() {
    }
    protected void unregisterPermissions() {
    }

    protected void registerCommands() {
    }
    protected void unregisterCommands() {
    }

    protected void registerPlaceholders() {
    }
    protected void unregisterPlaceholders() {
    }

    protected void registerListeners() {
    }
    protected void unregisterListeners() {
    }
}