package com.zfettostudios.zfuctone.model.value.action;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class PermissionAction implements Action {
    private boolean enable;
    private Type type;
    private ValueString target;
    private boolean allPlayersIsTargets;
    private String permission;
}
