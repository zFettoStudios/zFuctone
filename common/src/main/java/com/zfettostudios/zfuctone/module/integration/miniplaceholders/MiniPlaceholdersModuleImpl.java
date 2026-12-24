package com.zfettostudios.zfuctone.module.integration.miniplaceholders;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.PermissionConfig;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.module.integration.IntegrationHook;
import com.zfettostudios.zfuctone.module.integration.IntegrationModuleImpl;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import io.github.miniplaceholders.api.MiniPlaceholders;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class MiniPlaceholdersModuleImpl extends IntegrationModuleImpl implements MiniPlaceholdersModule {
    private final IntegrationHook<?> integration;
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.build(TaskScheduler.class,
        ZFuctone::taskScheduler);

    public MiniPlaceholdersModuleImpl() {
        if (isEnable()) integration = new MiniPlaceholdersIntegration();
        else integration = IntegrationHook.empty();
    }

    public boolean isEnable() {
        return isEnable(config().enable());
    }

    public @NonNull String getName() {
        return "MiniPlaceholders";
    }

    @Override
    public @NonNull IntegrationConfig.MiniPlaceholders config() {
        return ZFuctoneProvider.get().fileFacade().integration().miniplaceholders();
    }

    @Override
    public @NonNull PermissionConfig permission() {
        return ZFuctoneProvider.get().fileFacade().permission().integration().miniplaceholders();
    }

    @Override
    public @NonNull Component setPlaceholders(@NonNull
                                              PlatformUser sender,
                                              @NonNull String input, @NonNull TagResolver... tagResolvers) {
        requireNonNull(sender, "sender");
        requireNonNull(input, "input");
        requireNonNull(tagResolvers, "tagResolvers");

        return taskScheduler.get().runSync(() -> MiniMessage.miniMessage().deserialize(input,
            TagResolver.resolver(tagResolvers),
            audienceGlobalPlaceholders(),
            audiencePlaceholders(),
            globalPlaceholders()
        )).join();
    }

    @Override
    public @NonNull Class<? extends Module<MiniPlaceholdersModule>> moduleClass() {
        return MiniPlaceholdersModule.class;
    }

    @Override
    public @NonNull MiniPlaceholdersModule get() {
        return this;
    }

    @Override
    protected void registerPermissions() {
        permissionRegistry.get().register(moduleClass(), permission().name(), permission().type());
        permissionRegistry.get().register(moduleClass(), permission().use().name(), permission().use().type());
    }

    @Override
    protected void unregisterPermissions() {
        permissionRegistry.get().unregisterAll(moduleClass());
    }

    @Override
    public @NonNull TagResolver audiencePlaceholders() {
        if (isEnable()) return MiniPlaceholders.audiencePlaceholders();
        return TagResolver.empty();
    }

    @Override
    public @NonNull TagResolver globalPlaceholders() {
        if (isEnable()) return MiniPlaceholders.globalPlaceholders();
        return TagResolver.empty();
    }

    @Override
    public @NonNull TagResolver audienceGlobalPlaceholders() {
        if (isEnable()) return MiniPlaceholders.audienceGlobalPlaceholders();
        return TagResolver.empty();
    }

    @Override
    protected void onEnable() {
        integration.hook();
    }

    @Override
    protected void onDisable() {
        if (isPluginExits()) integration.unhook();
    }
}
