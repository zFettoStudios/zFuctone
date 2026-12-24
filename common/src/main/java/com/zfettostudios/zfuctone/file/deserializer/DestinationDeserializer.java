package com.zfettostudios.zfuctone.file.deserializer;

import com.zfettostudios.zfuctone.model.value.destination.ActionBar;
import com.zfettostudios.zfuctone.model.value.destination.BossBar;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.destination.HeadText;
import com.zfettostudios.zfuctone.model.value.destination.ScreenText;
import com.zfettostudios.zfuctone.model.value.destination.Title;
import com.zfettostudios.zfuctone.model.value.destination.Toast;
import com.zfettostudios.zfuctone.util.Utils;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class DestinationDeserializer extends ValueDeserializer<Destination> {
    @Override
    public Destination deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() == JsonToken.VALUE_STRING) {
            Destination.Type type = Utils.parseEnumOrDefault(context.readTree(parser), context,
                Destination.Type.class, Destination.Type.CHAT);

            return Destination.build(type);
        }

        if (parser.currentToken() != JsonToken.START_OBJECT) {
            parser.skipChildren();
            return Destination.empty();
        }

        JsonNode node = context.readTree(parser);
        Destination.Type type = Utils.parseEnumOrDefault(node.get("type"), context, Destination.Type.class,
            Destination.Type.CHAT);

        return switch (type) {
            case ACTION_BAR -> context.readTreeAsValue(node, ActionBar.class);
            case BOSS_BAR -> context.readTreeAsValue(node, BossBar.class);
            case BRAND, CHAT, TAB_FOOTER, TAB_HEADER -> Destination.build(type);
            case TITLE -> context.readTreeAsValue(node, Title.class);
            case TOAST -> context.readTreeAsValue(node, Toast.class);
            case HEAD_TEXT -> context.readTreeAsValue(node, HeadText.class);
            case SCREEN_TEXT -> context.readTreeAsValue(node, ScreenText.class);
        };
    }

    @Override
    public Destination getNullValue(DeserializationContext context) {
        return Destination.empty();
    }

    @Override
    public Destination getAbsentValue(DeserializationContext context) {
        return Destination.empty();
    }

    @Override
    public Destination getEmptyValue(DeserializationContext context) {
        return Destination.empty();
    }
}