package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.condition.Condition;
import com.zfettostudios.zfuctone.model.value.condition.EditionCondition;
import com.zfettostudios.zfuctone.model.value.condition.GameModeCondition;
import com.zfettostudios.zfuctone.model.value.condition.IntegerCondition;
import com.zfettostudios.zfuctone.util.Utils;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class ConditionDeserializer extends ValueDeserializer<Condition> {
    @Override
    public Condition deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return Condition.empty();
        }

        JsonNode node = context.readTree(parser);
        Condition.Type type = Utils.parseEnumOrDefault(node.get("type"), context, Condition.Type.class,
            Condition.Type.DEFAULT);

        return switch (type) {
            case DEFAULT, VERSION, WORLD_NAME, WORLD_TYPE, SERVER_NAME, PERMISSION ->
                context.readTreeAsValue(node, Condition.Impl.class);
            case BLOCK_RANGE, PROTOCOL_VERSION -> context.readTreeAsValue(node, IntegerCondition.class);
            case GAME_MODE -> context.readTreeAsValue(node, GameModeCondition.class);
            case EDITION -> context.readTreeAsValue(node, EditionCondition.class);
        };
    }

    @Override
    public Condition getEmptyValue(DeserializationContext context) {
        return Condition.empty();
    }

    @Override
    public Condition getAbsentValue(DeserializationContext context) {
        return Condition.empty();
    }

    @Override
    public Condition getNullValue(DeserializationContext context) {
        return Condition.empty();
    }
}
