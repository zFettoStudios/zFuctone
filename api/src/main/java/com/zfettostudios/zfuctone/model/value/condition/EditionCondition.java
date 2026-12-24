package com.zfettostudios.zfuctone.model.value.condition;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerEdition;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class EditionCondition implements Condition {
    private boolean enable;
    private PlayerEdition value;

    @Override
    public Type type() {
        return Type.EDITION;
    }
}