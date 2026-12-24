package com.zfettostudios.zfuctone.platform.user;

import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import com.zfettostudios.zfuctone.model.value.Sound;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.model.value.text.Component;
import com.zfettostudios.zfuctone.provider.FactoryProvider;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import net.kyori.adventure.audience.Audience;

import java.util.UUID;

public interface PlatformUser extends Audience {
    static @Nullable PlatformUser build(@NonNull UUID uuid) {
        return FactoryProvider.generalFactory().buildPlatformUser(uuid);
    }

    static @Nullable PlatformUser build(@NonNull Object rawUser) {
        return FactoryProvider.generalFactory().buildPlatformUser(rawUser);
    }

    @NonNull UUID getServerUUID();

    @NonNull <T> T getRawPlayer(@NonNull Class<T> type);
    @NonNull Object getRawPlayer();

    @NonNull UUID uuid();

    @NonNull String getName();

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

    @NonNull PlatformUser setOperator(boolean operator);

    @NonNull PlatformUser dispatchMessage(@NonNull Component message);
    @NonNull PlatformUser dispatchActionBar(@NonNull Component message, long stay);
    @NonNull PlatformUser dispatchBossBar(@NonNull Component message, @NonNull BossBar bossBar);
    @NonNull PlatformUser dispatchBrand(@NonNull Component message);
    @NonNull PlatformUser dispatchTitle(@NonNull Component title, @NonNull Component subtitle, @NonNull Times times);
    @NonNull PlatformUser dispatchTabHeader(@NonNull Component message);
    @NonNull PlatformUser dispatchTabFooter(@NonNull Component message);
    @NonNull PlatformUser dispatchToast(@NonNull Component title, @NonNull Toast toast);
    @NonNull PlatformUser dispatchHeadText(@NonNull Component message, @NonNull HeadText headText);
    @NonNull PlatformUser dispatchScreenText(@NonNull Component message, @NonNull ScreenText screenText);

    @NonNull PlatformUser playSound(@NonNull Sound sound);

    @NonNull PlatformUser executeCommand(@NonNull String command);
    @NonNull PlatformUser executeProxyCommand(@NonNull String command);

    @NonNull PlatformUser sendToServer(@NonNull String server);

    @NonNull PlatformUser sudoMessage(@NonNull Component message);

    @NonNull PlatformUser kick(@NonNull Component reason);

    @NonNull PlatformUser givePermission(@NonNull String permission);
    @NonNull PlatformUser takePermission(@NonNull String permission);

    boolean isConsole();
}