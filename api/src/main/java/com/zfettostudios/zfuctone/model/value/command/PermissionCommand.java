package com.zfettostudios.zfuctone.model.value.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor(onConstructor_ = @NonNull)
public class PermissionCommand {
    private boolean enable;
    private String name;
    private Actions actionsInAbsence;

    public static @NonNull PermissionCommand empty() {
        return new PermissionCommand(false, "", Actions.empty());
    }
}
