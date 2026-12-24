package com.zfettostudios.zfuctone.module.integration.viaversion;

import com.viaversion.viaversion.api.Via;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.constant.type.LocalizationType;
import com.zfettostudios.zfuctone.module.integration.IntegrationModuleImpl;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class ViaVersionModuleImpl extends IntegrationModuleImpl implements ViaVersionModule {
    private final LazyInstance<FileFacade> fileFacade = LazyInstance.build(FileFacade.class,
        ZFuctone::fileFacade);

    public boolean isEnable() {
        return isEnable(config().enable());
    }

    @Override
    public @NonNull IntegrationConfig.ViaVersion config() {
        return fileFacade.get().integration().viaversion();
    }

    @Override
    public @NonNull PermissionSetting permission() {
        return fileFacade.get().permission().integration().viaversion();
    }

    @Override
    public @NonNull Class<? extends Module<ViaVersionModule>> moduleClass() {
        return ViaVersionModule.class;
    }

    @Override
    public @NonNull ViaVersionModule get() {
        return this;
    }

    public @NonNull String getName() {
        return "ViaVersion";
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
    public @Nullable String getVersion(@NonNull UUID uuid) {
        requireNonNull(uuid, "uuid");

        if (isEnable()) return Via.getAPI().getPlayerProtocolVersion(uuid).getName();
        return null;
    }

    @Override
    public int getProtocolVersion(@NonNull UUID uuid) {
        requireNonNull(uuid, "uuid");

        if (isEnable()) return Via.getAPI().getPlayerVersion(uuid);
        return -1;
    }

    @Override
    public @Nullable String getDisplayVersion(@NonNull
                                              PlatformUser player) {
        requireNonNull(player, "player");

        if (!isEnable()) return null;

        ListOrString listOrString = fileFacade.get().localizationOrDefault(player.getLocale(), LocalizationType.PLAYER)
            .message().player().version().java().get(getProtocolVersion(player.uuid()));
        if (listOrString != null) return listOrString.asString();

        return getVersion(player.uuid());
    }
}
