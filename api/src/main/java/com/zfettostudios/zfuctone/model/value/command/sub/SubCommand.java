package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zfuctone.annotation.NonNull;

@Builder
@Getter(onMethod_ = @NonNull)
@Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
@Accessors(fluent = true)
public class SubCommand {
    private boolean enable;
    private boolean isInput;
    private InputType inputType;
    private Range range;
    private ValueString aliases;
    private boolean displayInTab;
    private String description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;

    public enum InputType {
        STRING,
        STRING_LINE,
        INTEGER,
        DOUBLE,
        LONG,
        FLOAT,
        BOOLEAN,
        PLAYER,
        WORLD,
        UUID
    }

    @Getter(onMethod_ = @NonNull)
    @Setter(onMethod_ = @NonNull, onParam_ = @NonNull)
    @Accessors(fluent = true)
    public static class Range {
        private boolean enable;
        private Number min;
        private Number max;
    }
}
