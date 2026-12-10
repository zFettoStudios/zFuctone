package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBossBar;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class MinecraftBossBarRender implements BossBarRender {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class)
        .get(ZFuctone::taskScheduler)
        .build();

    @Override
    public @NonNull BossBarRender render(@NonNull PlatformPlayer recipient, @NonNull Component component, @NonNull BossBar bossBar) {
        if (!recipient.isPlayer() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        UUID bossBarUUID = UUID.randomUUID();

        WrapperPlayServerBossBar addWrapper = new WrapperPlayServerBossBar(bossBarUUID, WrapperPlayServerBossBar.Action.ADD);

        addWrapper.setTitle(component);
        addWrapper.setHealth(bossBar.health());
        addWrapper.setOverlay(bossBar.overlay());
        addWrapper.setColor(bossBar.color());

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(addWrapper);

        taskScheduler.get().runAsyncLater(() ->
            ((MinecraftPlatformPlayer) recipient).user().sendPacket(new WrapperPlayServerBossBar(bossBarUUID, WrapperPlayServerBossBar.Action.REMOVE)), bossBar.times().stay());

        return this;
    }
}
