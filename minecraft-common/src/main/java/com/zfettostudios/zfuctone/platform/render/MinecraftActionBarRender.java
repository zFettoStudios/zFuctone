package com.zfettostudios.zfuctone.platform.render;

import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerActionBar;
import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.scheduler.TaskScheduler;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public class MinecraftActionBarRender implements ActionBarRender {
    private final LazyInstance<TaskScheduler> taskScheduler = LazyInstance.builder(TaskScheduler.class).get(ZFuctone::taskScheduler).build();

    @Override
    public @NonNull ActionBarRender render(@NonNull PlatformPlayer recipient, @NonNull Component component, long stay) {
        if (recipient.isConsole() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(new WrapperPlayServerActionBar(component));

        if (stay <= 30) return this;

        long remainingStay = stay - 30;
        long delay = Math.min(30, remainingStay);

        taskScheduler.get().runAsyncLater(() -> render(recipient, component, remainingStay), delay);

        return this;
    }
}
