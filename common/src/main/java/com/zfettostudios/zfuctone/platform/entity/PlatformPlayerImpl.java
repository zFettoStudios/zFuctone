package com.zfettostudios.zfuctone.platform.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.exception.InvalidTypeException;
import com.zfettostudios.zfuctone.file.FileFacade;
import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.Times;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.module.integration.floodgate.FloodgateModule;
import com.zfettostudios.zfuctone.module.integration.geyser.GeyserModule;
import com.zfettostudios.zfuctone.module.integration.luckperms.LuckPermsModule;
import com.zfettostudios.zfuctone.module.integration.viaversion.ViaVersionModule;
import com.zfettostudios.zfuctone.platform.adapter.PlatformPlayerAdapter;
import com.zfettostudios.zfuctone.platform.player.SoundPlayer;
import com.zfettostudios.zfuctone.platform.render.ActionBarRender;
import com.zfettostudios.zfuctone.platform.render.BossBarRender;
import com.zfettostudios.zfuctone.platform.render.BrandRender;
import com.zfettostudios.zfuctone.platform.render.ChatRender;
import com.zfettostudios.zfuctone.platform.render.TabListRender;
import com.zfettostudios.zfuctone.platform.render.TitleRender;
import com.zfettostudios.zfuctone.platform.render.ToastRender;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public abstract class PlatformPlayerImpl implements PlatformPlayer {
    protected static final LazyInstance<PlatformPlayerAdapter> playerAdapter = LazyInstance.builder(PlatformPlayerAdapter.class).get(ZFuctone::playerAdapter).build();
    protected static final LazyInstance<FileFacade> fileFacade = LazyInstance.builder(FileFacade.class).get(ZFuctone::fileFacade).build();
    protected static final LazyInstance<FloodgateModule> floodgateModule = LazyInstance.builder(FloodgateModule.class).get(zfuctone -> zfuctone.moduleController().get(FloodgateModule.class)).build();
    protected static final LazyInstance<ViaVersionModule> viaVersionModule = LazyInstance.builder(ViaVersionModule.class).get(zfuctone -> zfuctone.moduleController().get(ViaVersionModule.class)).build();
    protected static final LazyInstance<LuckPermsModule> luckPermsModule = LazyInstance.builder(LuckPermsModule.class).get(zfuctone -> zfuctone.moduleController().get(LuckPermsModule.class)).build();
    protected static final LazyInstance<GeyserModule> geyserModule = LazyInstance.builder(GeyserModule.class).get(zfuctone -> zfuctone.moduleController().get(GeyserModule.class)).build();

    protected static final LazyInstance<ActionBarRender> actionBarRender = LazyInstance.builder(ActionBarRender.class).get(zfuctone -> zfuctone.renderProvider().actionBarRender()).build();
    protected static final LazyInstance<BossBarRender> bossBarRender = LazyInstance.builder(BossBarRender.class).get(zfuctone -> zfuctone.renderProvider().bossBarRender()).build();
    protected static final LazyInstance<BrandRender> brandRender = LazyInstance.builder(BrandRender.class).get(zfuctone -> zfuctone.renderProvider().brandRender()).build();
    protected static final LazyInstance<TitleRender> titleRender = LazyInstance.builder(TitleRender.class).get(zfuctone -> zfuctone.renderProvider().titleRender()).build();
    protected static final LazyInstance<TabListRender> tabListRender = LazyInstance.builder(TabListRender.class).get(zfuctone -> zfuctone.renderProvider().tabListRender()).build();
    protected static final LazyInstance<ToastRender> toastRender = LazyInstance.builder(ToastRender.class).get(zfuctone -> zfuctone.renderProvider().toastRender()).build();
    protected static final LazyInstance<ChatRender> chatRender = LazyInstance.builder(ChatRender.class).get(zfuctone -> zfuctone.renderProvider().chatRender()).build();
    protected static final LazyInstance<SoundPlayer> soundPlayer = LazyInstance.builder(SoundPlayer.class).get(ZFuctone::soundPlayer).build();

    @Accessors(fluent = true)
    protected final UUID uuid;
    @Setter
    protected Object rawPlayer;

    @Override
    public int getEntityId() {
        return playerAdapter.get().getEntityId(rawPlayer);
    }

    @Override
    public <T> @NonNull T getRawPlayer(@NonNull Class<T> type) {
        if (type.isInstance(rawPlayer)) return type.cast(rawPlayer);

        throw new InvalidTypeException(type);
    }

    @Override
    public @NonNull String getNickname() {
        return playerAdapter.get().getNickname(rawPlayer);
    }

    @Override
    public @NonNull String getLocale() {
        if (!isOnline()) return "";
        return playerAdapter.get().getLocale(rawPlayer);
    }

    @Override
    public boolean isOperator() {
        return playerAdapter.get().isOperator(rawPlayer);
    }

    @Override
    public boolean isSneaking() {
        if (!isOnline()) return false;
        return playerAdapter.get().isSneaking(rawPlayer);
    }

    @Override
    public boolean isDead() {
        if (!isOnline()) return false;
        return playerAdapter.get().isDead(rawPlayer);
    }

    @Override
    public boolean isOnline() {
        return playerAdapter.get().isOnline(rawPlayer);
    }

    @Override
    public boolean hasPermission(@NonNull String permission) {
        if (!isOnline()) return false;
        if (luckPermsModule.get().isEnable()) return luckPermsModule.get().hasPermission(uuid, permission);

        return playerAdapter.get().hasPermission(rawPlayer, permission);
    }

    @Override
    public @NonNull String getWorldName() {
        return playerAdapter.get().getWorldName(rawPlayer);
    }

    @Override
    public @NonNull String getWorldEnvironment() {
        return playerAdapter.get().getWorldEnvironment(rawPlayer);
    }

    @Override
    public @NonNull PlatformPlayer setOperator(boolean operator) {
        playerAdapter.get().setOperator(rawPlayer, operator);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendMessage(@NonNull Component message) {
        if (isOnline()) chatRender.get().render(this, message);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendActionBar(@NonNull Component message, long stay) {
        if (isOnline()) actionBarRender.get().render(this, message, stay);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendBossBar(@NonNull Component message, @NonNull BossBar bossBar) {
        if (isOnline()) bossBarRender.get().render(this, message, bossBar);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendBrand(@NonNull Component message) {
        if (isOnline()) brandRender.get().render(this, message);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendTitle(@NonNull Component title, @NonNull Component subtitle, @NonNull Times times) {
        if (isOnline()) titleRender.get().render(this, title, subtitle, times);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendTabHeader(@NonNull Component message) {
        if (isOnline()) tabListRender.get().renderHeader(this, message);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendTabFooter(@NonNull Component message) {
        if (isOnline()) tabListRender.get().renderFooter(this, message);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendToast(@NonNull Component title, @NonNull Toast toast) {
        if (isOnline()) toastRender.get().render(this, title, toast);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer sendHeadText(@NonNull Component message, @NonNull HeadText headText) {
        return this;
    }

    @Override
    public @NonNull PlatformPlayer executeCommand(@NonNull String command) {
        if (isOnline()) playerAdapter.get().executeCommand(rawPlayer, command);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer executeProxyCommand(@NonNull String command) {
        if (isOnline()) playerAdapter.get().executeProxyCommand(rawPlayer, command);
        return this;
    }

    @Override
    public @NonNull PlatformPlayer playSound(@NonNull SoundSetting sound) {
        return this;
    }

    @Override
    public @NonNull PlayerGameMode getGamemode() {
        if (!isOnline()) return PlayerGameMode.UNKNOWN;
        return playerAdapter.get().getGamemode(rawPlayer);
    }

    @Override
    public boolean isPlayer() {
        return true;
    }

    @Override
    public boolean isConsole() {
        return false;
    }
}
