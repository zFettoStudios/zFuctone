package com.zfettostudios.zfuctone.module.integration.floodgate;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.config.setting.PermissionSetting;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;
import com.zfettostudios.zfuctone.module.Module;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.constant.type.LocalizationType;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.module.integration.IntegrationModuleImpl;
import com.zfettostudios.zfuctone.module.integration.geyser.GeyserModule;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import org.geysermc.floodgate.api.FloodgateApi;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

import static com.zfettostudios.zfuctone.util.Utils.requireNonNull;

public class FloodgateModuleImpl extends IntegrationModuleImpl implements FloodgateModule {
    private final LazyInstance<GeyserModule> geyser = LazyInstance.build(GeyserModule.class,
        zfuctone -> zfuctone.moduleController().get(GeyserModule.class));
    private final LazyInstance<FileFacade> fileFacade = LazyInstance.build(FileFacade.class,
        ZFuctone::fileFacade);

    @Override
    public @NonNull String getName() {
        return "Floodgate";
    }

    @Override
    public boolean isEnable() {
        return isEnable(config().enable());
    }

    @Override
    public @NonNull IntegrationConfig.Floodgate config() {
        return fileFacade.get().integration().floodgate();
    }

    @Override
    public @NonNull PermissionSetting permission() {
        return fileFacade.get().permission().integration().floodgate();
    }

    @Override
    public @NonNull Class<? extends Module<FloodgateModule>> moduleClass() {
        return FloodgateModule.class;
    }

    @Override
    public @NonNull FloodgateModule get() {
        return this;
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
    public @NonNull PlayerEdition getEdition(@NonNull UUID uuid) {
        requireNonNull(uuid, "uuid");

        if (isEnable()) {
            if (isBedrockEdition(uuid)) return PlayerEdition.BEDROCK;
            else return PlayerEdition.JAVA;
        }

        return PlayerEdition.JAVA;
    }

    @Override
    public @Nullable String getDisplayEdition(@NonNull
                                              PlatformUser player) {
        requireNonNull(player, "player");

        if (!isEnable()) return null;

        Localization.Message.Player.Edition localization = fileFacade.get().localizationOrDefault(player.getLocale(),
            LocalizationType.PLAYER).message().player().edition();

        return switch (getEdition(player.uuid())) {
            case JAVA -> localization.java().asString();
            case BEDROCK -> localization.bedrock().asString();
            case HYTALE, UNKNOWN -> null;
        };
    }

    @Override
    public @Nullable String getVersion(@NonNull UUID uuid) {
        requireNonNull(uuid, "uuid");

        if (isEnable()) return FloodgateApi.getInstance().getPlayer(uuid).getVersion();
        return null;
    }

    @Override
    public @Nullable String getDisplayVersion(@NonNull
                                              PlatformUser player) {
        requireNonNull(player, "player");

        if (!isEnable()) return null;

        int protocol = geyser.get().getProtocolVersion(player.uuid());
        if (protocol == -1) return null;

        ListOrString listOrString = fileFacade.get().localizationOrDefault(player.getLocale(), LocalizationType.PLAYER)
            .message().player().version().bedrock().get(protocol);
        if (listOrString != null) return listOrString.asString();

        return getVersion(player.uuid());
    }

    private boolean isBedrockEdition(UUID uuid) {
        return FloodgateApi.getInstance().getPlayer(uuid) != null;
    }
}
