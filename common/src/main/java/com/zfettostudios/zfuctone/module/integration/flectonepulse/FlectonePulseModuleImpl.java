package com.zfettostudios.zfuctone.module.integration.flectonepulse;

import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.module.integration.IntegrationModuleImpl;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import net.flectone.pulse.FlectonePulse;
import net.flectone.pulse.FlectonePulseAPI;
import net.flectone.pulse.module.message.join.JoinModule;
import net.flectone.pulse.module.message.quit.QuitModule;
import net.flectone.pulse.platform.controller.ModuleController;
import com.zfettostudios.zfuctone.annotation.NonNull;

import static java.util.Objects.requireNonNull;

public class FlectonePulseModuleImpl extends IntegrationModuleImpl<FlectonePulseModule> implements FlectonePulseModule {
    @Override
    public String getName() {
        return "FlectonePulse";
    }

    @Override
    public @NonNull FlectonePulseModule get() {
        return this;
    }

    @Override
    public @NonNull IntegrationConfig.FlectonePulse config() {
        return ZFuctoneProvider.get().fileFacade().integration().flectonepulse();
    }

    @Override
    public @NonNull FlectonePulseModule disableModule(@NonNull String name) {
        requireNonNull(name, "name");

        return this;
    }

    @Override
    public @NonNull FlectonePulseModule enableModule(@NonNull String name) {
        requireNonNull(name, "name");

        return this;
    }

    @Override
    public @NonNull PermissionSetting permission() {
        return ZFuctoneProvider.get().fileFacade().permission().integration().flectonepulse();
    }

    @Override
    public @NonNull Class<? extends Module<FlectonePulseModule>> moduleClass() {
        return FlectonePulseModule.class;
    }

    @Override
    public boolean isEnable() {
        return isEnable(config().enable());
    }

    @Override
    protected void registerPermissions() {
        permissionRegistry.get().register(moduleClass(), permission().name(), permission().type());
    }

    @Override
    protected void unregisterPermissions() {
        permissionRegistry.get().unregisterAll(moduleClass());
    }
}
