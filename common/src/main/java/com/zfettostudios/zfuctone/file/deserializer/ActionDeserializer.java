package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.action.Action;
import com.zfettostudios.zfuctone.model.value.action.ConditionAction;
import com.zfettostudios.zfuctone.model.value.action.CoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.ExecuteCommandAction;
import com.zfettostudios.zfuctone.model.value.action.PermissionAction;
import com.zfettostudios.zfuctone.model.value.action.PlaySoundAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.action.SendToServerAction;
import com.zfettostudios.zfuctone.model.value.action.SudoMessageAction;
import com.zfettostudios.zfuctone.util.Utils;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;


public class ActionDeserializer extends ValueDeserializer<Action> {
    @Override
    public Action deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return Action.empty();
        }

        JsonNode node = context.readTree(parser);
        Action.Type type = Utils.parseEnumOrDefault(node.get("type"), context, Action.Type.class,
            Action.Type.SEND_MESSAGE);

        return switch (type) {
            case SEND_MESSAGE -> context.readTreeAsValue(node, SendMessageAction.class);
            case PLAY_SOUND -> context.readTreeAsValue(node, PlaySoundAction.class);
            case EXECUTE_COMMAND -> context.readTreeAsValue(node, ExecuteCommandAction.class);
            case SEND_TO_SERVER -> context.readTreeAsValue(node, SendToServerAction.class);
            case GIVE_PERMISSION, TAKE_PERMISSION -> context.readTreeAsValue(node, PermissionAction.class);
            case SUDO_MESSAGE -> context.readTreeAsValue(node, SudoMessageAction.class);
            case CORE_COMPONENT -> context.readTreeAsValue(node, CoreComponentAction.class);
            case CONDITION -> context.readTreeAsValue(node, ConditionAction.class);
        };
    }

    @Override
    public Action deserialize(JsonParser parser, DeserializationContext context, Action value) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return value;
        }

        return deserialize(parser, context);
    }

    @Override
    public Action getNullValue(DeserializationContext context) {
        return Action.empty();
    }

    @Override
    public Action getAbsentValue(DeserializationContext context) {
        return Action.empty();
    }

    @Override
    public Action getEmptyValue(DeserializationContext context) {
        return Action.empty();
    }
}
