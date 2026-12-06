package com.zfettostudios.zfuctone.model.value.command;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Getter
@Setter
@Accessors(fluent = true)
public class Command {
    private @Nullable List<Command> commands;
    private boolean enable;
    private List<String> aliases;
    private boolean displayInTab;
    private String description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;
}