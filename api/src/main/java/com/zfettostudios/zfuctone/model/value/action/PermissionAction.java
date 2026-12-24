package com.zfettostudios.zfuctone.model.value.action;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.text.ListOrString;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
@AllArgsConstructor
public class PermissionAction implements Action {
    private boolean enable;
    private Type type;
    private Targets targets;
    private ListOrString permission;

    public static class PermissionActionBuilder {
        public @NonNull PermissionAction build() {
            if (type == null) type = Type.GIVE_PERMISSION;
            if (targets == null) targets = Targets.empty();
            if (permission == null) permission = ListOrString.empty();

            return new PermissionAction(enable, type, targets, permission);
        }
    }
}
