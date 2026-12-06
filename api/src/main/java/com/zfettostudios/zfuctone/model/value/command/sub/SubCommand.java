package com.zfettostudios.zfuctone.model.value.command.sub;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;

import java.util.List;

@Getter
@Setter
@Accessors(fluent = true)
public class SubCommand {
    private boolean enable;
    private List<String> aliases;
    private boolean displayInTab;
    private String description;
    private PermissionCommand permission;
    private Actions actions;
    private SubCommands subCommands;
}
