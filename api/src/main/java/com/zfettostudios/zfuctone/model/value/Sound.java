package com.zfettostudios.zfuctone.model.value;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
@NoArgsConstructor
public class Sound {
    private float volume;
    private float pitch;
    private Category category;
    private String name;

    public enum Category {
        MASTER,
        MUSIC,
        RECORD,
        WEATHER,
        BLOCK,
        HOSTILE,
        NEUTRAL,
        PLAYER,
        AMBIENT,
        VOICE
    }
}
