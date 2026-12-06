package com.zfettostudios.zfuctone.model.value.action;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

@Getter
@Setter
@Accessors(fluent = true)
public class PermissionAction implements Action {
    private boolean enable;
    private @NonNull Type type;
    private @NonNull ValueString target;
    private boolean allPlayersIsTargets;
    private @NonNull String permission;
}
