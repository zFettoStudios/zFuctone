package com.zfettostudios.zfuctone.model.value.command;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.constant.minecraft.world.PermissionType;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class PermissionCommand {
    private boolean enable;
    private @NonNull String name;
    private @NonNull String description;
    private @NonNull PermissionType type;
    private @NonNull Actions actionsInAbsence;
}
