package com.zfettostudios.zfuctone.platform.entity;

import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import com.zfettostudios.zfuctone.model.value.Sound;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import net.kyori.adventure.text.Component;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.UUID;

public interface PlatformPlayer {

    static @Nullable PlatformPlayer build(@NonNull UUID uuid) {
        return FactoryProvider.playerFactory().build(uuid);
    }

    static @Nullable PlatformPlayer build(@NonNull Object rawPlayer) {
        return FactoryProvider.playerFactory().build(rawPlayer);
    }

    int getEntityId();

    @NonNull <T> T getRawPlayer(@NonNull Class<T> type);

    @NonNull Object getRawPlayer();

    @NonNull UUID uuid();

    @NonNull String getNickname();

    @NonNull String getLocale();

    @NonNull String getIP();

    int getProtocolVersion();

    @NonNull String getVersion();

    @NonNull String getDisplayVersion();

    @NonNull PlayerEdition getEdition();

    @NonNull String getDisplayEdition();

    @NonNull PlayerGameMode getGamemode();

    @NonNull String getWorldName();

    @NonNull String getWorldEnvironment();

    int getPing();

    boolean hasPermission(@NonNull String permission);

    boolean isOperator();
    boolean isSneaking();
    boolean isDead();
    boolean isOnline();

    @NonNull PlatformPlayer setOperator(boolean operator);

    @NonNull PlatformPlayer sendMessage(@NonNull Component message);
    @NonNull PlatformPlayer sendActionBar(@NonNull Component message, long stay);
    @NonNull PlatformPlayer sendBossBar(@NonNull Component message, @NonNull BossBar bossBar);
    @NonNull PlatformPlayer sendBrand(@NonNull Component message);
    @NonNull PlatformPlayer sendTitle(@NonNull Component title, @NonNull Component subtitle, @NonNull Times times);
    @NonNull PlatformPlayer sendTabHeader(@NonNull Component message);
    @NonNull PlatformPlayer sendTabFooter(@NonNull Component message);
    @NonNull PlatformPlayer sendToast(@NonNull Component title, @NonNull Toast toast);
    @NonNull PlatformPlayer sendHeadText(@NonNull Component message, @NonNull HeadText headText);
    @NonNull PlatformPlayer sendScreenText(@NonNull Component message, @NonNull ScreenText screenText);

    @NonNull PlatformPlayer playSound(@NonNull Sound sound);

    @NonNull PlatformPlayer executeCommand(@NonNull ValueString command);
    @NonNull PlatformPlayer executeProxyCommand(@NonNull ValueString command);

    @NonNull PlatformPlayer sudoMessage(@NonNull Component message);

    @NonNull PlatformPlayer kick(@NonNull Component reason);

    @NonNull PlatformPlayer givePermission(@NonNull ValueString permission);
    @NonNull PlatformPlayer takePermission(@NonNull ValueString permission);

    boolean isPlayer();

    @NonNull String getTabHeader();
    @NonNull String getTabFooter();
}