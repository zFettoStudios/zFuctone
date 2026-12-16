package com.zfettostudios.zfuctone.model.value.command;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;

import java.util.List;

@Builder
@Getter
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class CommandValue {
    private @Nullable List<CommandValue> values;
    private boolean enable;
    private ValueString aliases;
    private boolean displayInTab;
    private ValueString description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;
}