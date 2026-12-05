package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.Range;
import java.util.Locale;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class RangeDeserializer extends ValueDeserializer<Range> {

    @Override
    public Range deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        JsonToken token = parser.currentToken();

        if (token == JsonToken.VALUE_STRING) {
            Range.Type scopeType = parseScopeType(parser.getString());
            if (scopeType != null) return new Range(scopeType, null, 0);

            return Range.DEFAULT;
        }

        if (token != null && token.isNumeric())
            return new Range(Range.Type.BLOCKS, null, parser.getIntValue());

        if (token == JsonToken.START_OBJECT) {
            JsonNode node = context.readTree(parser);
            if (node == null || !node.isObject()) return null;

            Range.Type type = parseType(node.path("type"), context);
            if (type == null) return null;

            if (type == Range.Type.BLOCKS)
                return new Range(Range.Type.BLOCKS, null, node.path("blocks").asInt(0));

            if (type == Range.Type.PROXY || type == Range.Type.SERVER || type == Range.Type.PLAYER)
                return new Range(type, null, 0);

            JsonNode valueNode = node.path("value");

            return new Range(type,
                valueNode.isMissingNode() || valueNode.isNull() ? null : valueNode.asString(null),
                -1);
        }

        return null;
    }

    private Range.Type parseScopeType(String raw) {
        if (raw == null || raw.isBlank()) return null;

        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "PROXY" -> Range.Type.PROXY;
            case "SERVER" -> Range.Type.SERVER;
            case "PLAYER" -> Range.Type.PLAYER;
            default -> null;
        };
    }

    private Range.Type parseType(JsonNode typeNode, DeserializationContext context) {
        if (typeNode == null || typeNode.isMissingNode() || typeNode.isNull()) return null;

        try {
            return context.readTreeAsValue(typeNode, Range.Type.class);
        } catch (JacksonException _) {
            return parseScopeType(typeNode.asString(null));
        }
    }
}