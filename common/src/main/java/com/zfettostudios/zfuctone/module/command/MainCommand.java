package com.zfettostudios.zfuctone.module.command;

import com.zfettostudios.zfuctone.model.constant.type.LifecycleType;
import com.zfettostudios.zfuctone.model.value.Targets;
import com.zfettostudios.zfuctone.model.value.action.Actions;
import com.zfettostudios.zfuctone.model.value.action.CoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.command.CommandValue;
import com.zfettostudios.zfuctone.model.value.command.PermissionCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommand;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommands;
import com.zfettostudios.zfuctone.model.value.condition.Condition;
import com.zfettostudios.zfuctone.model.value.destination.Destination;

import java.util.List;

public class MainCommand extends CommandValue {
    public MainCommand() {
        super(
            null,
            true,
            new String[]{"zfuctone", "zf"},
            true,
            ListOrString.build("<localization:command.zfuctone.description>"),
            new PermissionCommand(true, "zfuctone.command.zfuctone", new Actions(true,
                List.of(new SendMessageAction(
                    true,
                    new Targets(
                        ListOrString.build("<sender>"),
                        false,
                        false,
                        false,
                        Condition.empty()
                    ),
                    ListOrString.build("<localization:absence_permission>"),
                    new Destination.Impl(Destination.Type.CHAT)
                ))
            )),
            new Actions(true,
                List.of(new SendMessageAction(
                    true,
                    new Targets(
                        ListOrString.build("<sender>"),
                        false,
                        false,
                        false,
                        Condition.empty()
                    ),
                    ListOrString.build("<localization:command.zfuctone.lack_of_arguments>"),
                    new Destination.Impl(Destination.Type.CHAT)
                ))),
            new SubCommands(true,
                List.of(new SubCommand(
                    true,
                    false,
                    SubCommand.InputType.STRING,
                    SubCommand.Range.empty(),
                    ListOrString.build("reload"),
                    true,
                    ListOrString.build("<localization:command.zfuctone.reload.description>"),
                    new PermissionCommand(true, "zfuctone.command.zfuctone.reload", new Actions(true,
                        List.of(new SendMessageAction(
                            true,
                            new Targets(
                                ListOrString.build("<sender>"),
                                false,
                                false,
                                false,
                                Condition.empty()
                            ),
                            ListOrString.build("<localization:absence_permission>"),
                            new Destination.Impl(Destination.Type.CHAT)
                        ))
                    )),
                    new Actions(true,
                        List.of(
                            new CoreComponentAction(
                                true,
                                LifecycleType.RELOAD,
                                CoreComponentAction.ComponentType.ALL,
                                ListOrString.empty()
                            ),
                            new SendMessageAction(
                                true,
                                new Targets(
                                    ListOrString.build("<sender>"),
                                    false,
                                    false,
                                    false,
                                    Condition.empty()
                                ),
                                ListOrString.build("<localization:command.zfuctone.reload.success>"),
                                new Destination.Impl(Destination.Type.CHAT)
                            )
                        )),
                    SubCommands.empty()
                ))
            )
        );
    }
}