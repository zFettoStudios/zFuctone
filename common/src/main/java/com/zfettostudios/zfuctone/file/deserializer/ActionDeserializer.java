package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.action.Action;
import com.zfettostudios.zfuctone.model.value.action.CoreComponentAction;
import com.zfettostudios.zfuctone.model.value.action.ExecuteCommandAction;
import com.zfettostudios.zfuctone.model.value.action.PermissionAction;
import com.zfettostudios.zfuctone.model.value.action.PlaySoundAction;
import com.zfettostudios.zfuctone.model.value.action.SendMessageAction;
import com.zfettostudios.zfuctone.model.value.action.SendToServerAction;
import com.zfettostudios.zfuctone.model.value.action.SudoMessageAction;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

import java.util.Locale;

public class ActionDeserializer extends ValueDeserializer<Action> {

    @Override
    public Action deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) return null;

        JsonNode node = context.readTree(parser);
        if (node == null || !node.isObject()) return null;

        Action.Type type = parseType(node.path("type"));
        if (type == null) return null;

        Class<? extends Action> actionClass = switch (type) {
            case SEND_MESSAGE -> SendMessageAction.class;
            case PLAY_SOUND -> PlaySoundAction.class;
            case EXECUTE_COMMAND -> ExecuteCommandAction.class;
            case SEND_TO_SERVER -> SendToServerAction.class;
            case GRANT_PERMISSION, TAKE_PERMISSION -> PermissionAction.class;
            case SUDO_MESSAGE -> SudoMessageAction.class;
            case CORE_COMPONENT -> CoreComponentAction.class;
        };

        return context.readTreeAsValue(node, actionClass);
    }

    private Action.Type parseType(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) return null;

        try {
            return Action.Type.valueOf(node.asString().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
