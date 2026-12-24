package com.zfettostudios.zfuctone.platform.player;

import com.github.retrooper.packetevents.protocol.sound.SoundCategory;
import com.github.retrooper.packetevents.protocol.sound.Sounds;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntitySoundEffect;
import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.platform.user.MinecraftUser;
import com.zfettostudios.zfuctone.platform.user.PlatformUser;
import com.zfettostudios.zfuctone.annotation.NonNull;

public class MinecraftSoundPlayer implements SoundPlayer {
    @Override
    public @NonNull SoundPlayer play(@NonNull
                                     PlatformUser recipient, @NonNull SoundSetting sound) {
        if (!recipient.isConsole() || ((MinecraftUser) recipient).user().getChannel() == null
            || !sound.enable()) return this;

        ((MinecraftUser) recipient).user().sendPacket(new WrapperPlayServerEntitySoundEffect(
            Sounds.getByNameOrCreate(sound.name()),
            SoundCategory.valueOf(sound.category().name()),
            recipient.getEntityId(),
            sound.volume(),
            sound.pitch()
        ));

        return this;
    }
}
