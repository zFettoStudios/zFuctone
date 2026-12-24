package com.zfettostudios.zfuctone.file.serializer;

import com.zfettostudios.zfuctone.model.value.action.Action;
import com.zfettostudios.zfuctone.model.value.action.ConditionAction;
import com.zfettostudios.zfuctone.model.value.action.CoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.ExecuteCommandAction;
import com.zfettostudios.zfuctone.model.value.action.PermissionAction;
import com.zfettostudios.zfuctone.model.value.action.PlaySoundAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.action.SendToServerAction;
import com.zfettostudios.zfuctone.model.value.action.SudoMessageAction;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ActionSerializer extends ValueSerializer<Action> {
    @Override
    public void serialize(Action value, JsonGenerator generator, SerializationContext context) throws JacksonException {
        generator.writeStartObject();

        generator.writeBooleanProperty("enable", value.enable());
        generator.writeStringProperty("type", value.type().name());

        switch (value) {
            case SendMessageAction action -> writeSendMessage(action, generator);
            case ConditionAction action -> writeCondition(action, generator);
            case CoreComponentAction action -> writeCoreComponent(action, generator);
            case ExecuteCommandAction action -> writeExecuteCommand(action, generator);
            case PermissionAction action -> writePermission(action, generator);
            case PlaySoundAction action -> writePlaySound(action, generator);
            case SendToServerAction action -> writeSendToServer(action, generator);
            case SudoMessageAction action -> writeSudoMessage(action, generator);
            default -> {}
        }

        generator.writeEndObject();
    }

    private void writeSudoMessage(SudoMessageAction action, JsonGenerator generator) {
        generator.writePOJOProperty("senders", action.senders());
        generator.writePOJOProperty("message", action.message());
    }

    private void writeSendToServer(SendToServerAction action, JsonGenerator generator) {
        generator.writePOJOProperty("targets", action.targets());
        generator.writeStringProperty("server", action.server());
    }

    private void writePlaySound(PlaySoundAction action, JsonGenerator generator) {
        generator.writePOJOProperty("recipients", action.recipients());
        generator.writeNumberProperty("volume", action.volume());
        generator.writeNumberProperty("pitch", action.pitch());
        generator.writeStringProperty("category", action.category().name());
        generator.writeStringProperty("name", action.name());
    }

    private void writePermission(PermissionAction action, JsonGenerator generator) {
        generator.writePOJOProperty("targets", action.targets());
        generator.writePOJOProperty("permission", action.permission());
    }

    private void writeExecuteCommand(ExecuteCommandAction action, JsonGenerator generator) {
        generator.writePOJOProperty("senders", action.senders());
        generator.writeBooleanProperty("as_operator", action.asOperator());
        generator.writePOJOProperty("command", action.command());
    }

    private void writeSendMessage(SendMessageAction action, JsonGenerator generator) {
        generator.writePOJOProperty("recipients", action.recipients());
        generator.writePOJOProperty("message", action.message());
        generator.writePOJOProperty("destination", action.destination());
    }

    private void writeCondition(ConditionAction action, JsonGenerator generator) {
        generator.writePOJOProperty("condition", action.condition());
        generator.writePOJOProperty("on", action.on());
    }

    private void writeCoreComponent(CoreComponentAction action, JsonGenerator generator) {
        generator.writeStringProperty("lifecycle_type", action.lifecycleType().name());
        generator.writeStringProperty("component_type", action.componentType().name());
        generator.writePOJOProperty("argument", action.argument());
    }
}
