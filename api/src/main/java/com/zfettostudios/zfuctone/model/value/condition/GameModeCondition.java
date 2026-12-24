package com.zfettostudios.zfuctone.model.value.condition;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.constant.minecraft.player.PlayerGameMode;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class GameModeCondition implements Condition {
    private boolean enable;
    private PlayerGameMode value;

    @Override
    public Type type() {
        return Type.GAME_MODE;
    }
}
