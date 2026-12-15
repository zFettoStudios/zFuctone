package com.zfettostudios.zfuctone.module.integration.geyser;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.provider.ZFuctoneProvider;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.module.integration.IntegrationModuleImpl;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.connection.GeyserConnection;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.UUID;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

@RequiredArgsConstructor
public class GeyserModuleImpl extends IntegrationModuleImpl implements GeyserModule {
    @Override
    public @NonNull String getName() {
        return "Geyser";
    }

    @Override
    public boolean isEnable() {
        return isEnable(config().enable());
    }

    @Override
    public @NonNull IntegrationConfig.Geyser config() {
        return ZFuctoneProvider.get().fileFacade().integration().geyser();
    }

    @Override
    public @NonNull PermissionSetting permission() {
        return ZFuctoneProvider.get().fileFacade().permission().integration().geyser();
    }

    @Override
    protected void registerPermissions() {
        permissionRegistry.get().register(moduleClass(), permission().name(), permission().type());
    }

    @Override
    protected void unregisterPermissions() {
        permissionRegistry.get().unregisterAll(moduleClass());
    }

    @Override
    public @NonNull Class<? extends Module<GeyserModule>> moduleClass() {
        return GeyserModule.class;
    }

    @Override
    public @NonNull GeyserModule get() {
        return this;
    }

    @Override
    public int getProtocolVersion(@NonNull UUID uuid) {
        requireNonNull(uuid, "uuid");

        if (!isEnable()) return -1;

        GeyserConnection connection = GeyserApi.api().connectionByUuid(uuid);
        if (connection == null) return -1;

        return connection.protocolVersion();
    }
}
