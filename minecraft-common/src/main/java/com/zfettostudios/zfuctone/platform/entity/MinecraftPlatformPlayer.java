package com.zfettostudios.zfuctone.platform.entity;

import lombok.Getter;
import lombok.experimental.Accessors;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisconnect;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.model.constant.type.LocalizationType;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;

import java.util.UUID;

@Getter
@Accessors(fluent = true)
public class MinecraftPlatformPlayer extends PlatformPlayerImpl {
    private final User user;

    public MinecraftPlatformPlayer(UUID uuid, Object rawPlayer, User user) {
        super(uuid);

        this.rawPlayer = rawPlayer;
        this.user = user;
    }

    @Override
    public @NonNull String getIP() {
        return user.getAddress().getAddress().getHostAddress();
    }

    @Override
    public int getPing() {
        return PacketEvents.getAPI().getPlayerManager().getPing(rawPlayer);
    }

    @Override
    public @NonNull PlatformPlayer sendScreenText(@NonNull Component message, @NonNull ScreenText screenText) {
        return null;
    }

    @Override
    public @NonNull PlatformPlayer sudoMessage(@NonNull Component message) {
        return null;
    }

    @Override
    public int getProtocolVersion() {
        int protocol = -1;

        switch (getEdition()) {
            case JAVA -> protocol = viaVersionModule.get().getProtocolVersion(uuid);
            case BEDROCK -> protocol = geyserModule.get().getProtocolVersion(uuid);
        }

        if (protocol == -1) protocol = user.getClientVersion().getProtocolVersion();

        return protocol;
    }

    @Override
    public @NonNull String getVersion() {
        String version = null;

        switch (getEdition()) {
            case JAVA -> version = viaVersionModule.get().getVersion(uuid);
            case BEDROCK -> version = floodgateModule.get().getVersion(uuid);
        }

        if (version == null) version = user.getClientVersion().getReleaseName();

        return version;
    }

    @Override
    public @NonNull String getDisplayVersion() {
        String version = null;

        switch (getEdition()) {
            case JAVA -> version = viaVersionModule.get().getDisplayVersion(this);
            case BEDROCK -> version = floodgateModule.get().getDisplayVersion(this);
        }

        if (version == null) {
            int protocolVersion = getProtocolVersion();

            ValueString valueString = fileFacade.get().localizationOrDefault(getLocale(), LocalizationType.PLAYER)
                .message().player().version().java().get(protocolVersion);

            if (valueString != null) version = valueString.asString();
        }

        return version != null ? version : getVersion();
    }

    @Override
    public @NonNull PlayerEdition getEdition() {
        return floodgateModule.get().getEdition(uuid);

    }

    @Override
    public @NonNull String getDisplayEdition() {
        String edition = floodgateModule.get().getDisplayEdition(this);
        if (edition != null) return edition;

        ValueString valueString = fileFacade.get().localizationOrDefault(getLocale(), LocalizationType.PLAYER).message().player().edition().java();
        if (valueString != null) return valueString.asString();

        return getEdition().name();
    }

    @Override
    public @NonNull PlatformPlayer kick(@NonNull Component reason) {
        user.sendPacket(new WrapperPlayServerDisconnect(reason));
        user.closeConnection();

        return this;
    }

    @Override
    public @NonNull PlatformPlayer grantPermission(@NonNull String permission) {
        return null;
    }

    @Override
    public @NonNull PlatformPlayer takePermission(@NonNull String permission) {
        return null;
    }

    @Override
    public @NonNull String getTabHeader() {
        return "";
    }

    @Override
    public @NonNull String getTabFooter() {
        return "";
    }
}
