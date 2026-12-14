package com.zfettostudios.zfuctone.platform.player;

import com.github.retrooper.packetevents.protocol.sound.SoundCategory;
import com.github.retrooper.packetevents.protocol.sound.Sounds;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntitySoundEffect;
import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.platform.entity.MinecraftPlatformPlayer;
import com.zfettostudios.zfuctone.platform.entity.PlatformPlayer;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftSoundPlayer implements SoundPlayer {
    @Override
    public @NonNull SoundPlayer play(@NonNull PlatformPlayer recipient, @NonNull SoundSetting sound) {
        if (!recipient.isPlayer() || ((MinecraftPlatformPlayer) recipient).user().getChannel() == null
            || !sound.enable()) return this;

        ((MinecraftPlatformPlayer) recipient).user().sendPacket(new WrapperPlayServerEntitySoundEffect(
            Sounds.getByNameOrCreate(sound.name()),
            SoundCategory.valueOf(sound.category().name()),
            recipient.getEntityId(),
            sound.volume(),
            sound.pitch()
        ));

        return this;
    }
}
