package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.config.setting.SoundSetting;
import com.zfettostudios.zfuctone.model.constant.minecraft.world.SoundCategory;
import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class PlaySoundAction extends SoundSetting implements Action {
    private boolean enable;
    private @NonNull ValueString recipient;
    private boolean allPlayersIsRecipients;
    private float volume;
    private float pitch;
    private @NonNull SoundCategory category;
    private @NonNull String name;

    @Override
    public @NonNull Type type() {
        return Type.PLAY_SOUND;
    }
}
