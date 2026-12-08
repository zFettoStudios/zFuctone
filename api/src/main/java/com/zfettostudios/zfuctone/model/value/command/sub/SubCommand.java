package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.string.ValueString;
import org.jspecify.annotations.NonNull;

import java.util.List;

@Getter
@Setter
@Accessors(fluent = true)
public class SubCommand {
    private boolean enable;
    private boolean isInput;
    private @NonNull InputType inputType;
    private @NonNull ValueString aliases;
    private boolean displayInTab;
    private @NonNull String description;
    private @NonNull PermissionCommand permission;
    private @NonNull Actions actions;
    private @NonNull SubCommands subCommands;

    public enum InputType {
        STRING,
        STRING_LINE,
        NUMBER,
        BOOLEAN,
        PLAYER,
        WORLD,
    }
}
