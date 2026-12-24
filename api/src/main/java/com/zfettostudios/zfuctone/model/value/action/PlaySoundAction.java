package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Sound;
import com.zfettostudios.zfuctone.model.value.Targets;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class PlaySoundAction extends Sound implements Action {
    private boolean enable;
    private Targets recipients;
    private float volume;
    private float pitch;
    private Category category;
    private String name;

    @Override
    public @NonNull Type type() {
        return Type.PLAY_SOUND;
    }

    public static class PlaySoundActionBuilder {
        public @NonNull PlaySoundAction build() {
            if (recipients == null) recipients = Targets.empty();
            if (category == null) category = Category.MASTER;
            if (name == null) name = "";

            return new PlaySoundAction(enable, recipients, volume, pitch, category, name);
        }
    }
}
