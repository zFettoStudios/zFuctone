package com.zfettostudios.zfuctone.file.deserializer;

import lombok.RequiredArgsConstructor;

import com.zfettostudios.zfuctone.annotation.config.ListOrString;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RequiredArgsConstructor
public class ListDeserializer extends ValueDeserializer<List<Object>> {
    private final ValueDeserializer<Object> elementDeserializer;
    private final boolean listOrString;

    public ListDeserializer() {
        this.elementDeserializer = null;
        this.listOrString = false;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        boolean hasAnnotation = property.getAnnotation(ListOrString.class) != null;
        JavaType listType = property.getType();
        ValueDeserializer<Object> resolved = null;

        if (listType != null) {
            JavaType elementType = listType.containedType(0);
            if (elementType != null) resolved = context.findContextualValueDeserializer(elementType, property);
        }

        if (resolved == null && !hasAnnotation) return this;
        return new ListDeserializer(resolved, hasAnnotation);
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    @Override
    public Boolean supportsUpdate(DeserializationConfig config) {
        return Boolean.TRUE;
    }

    @Override
    public List<Object> getAbsentValue(DeserializationContext context) {
        return new CopyOnWriteArrayList<>();
    }

    @Override
    public List<Object> getNullValue(DeserializationContext context) {
        return new CopyOnWriteArrayList<>();
    }

    @Override
    public List<Object> getEmptyValue(DeserializationContext context) {
        return new CopyOnWriteArrayList<>();
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() == JsonToken.VALUE_NULL) return new CopyOnWriteArrayList<>();

        return deserialize(parser, context, new CopyOnWriteArrayList<>());
    }

    @Override
    public List<Object> deserialize(JsonParser parser, DeserializationContext context, List<Object> value) throws JacksonException {
        if (value == null) value = new CopyOnWriteArrayList<>();
        else {
            try {
                value.clear();
            } catch (UnsupportedOperationException e) {
                value = new CopyOnWriteArrayList<>();
            }
        }

        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NULL) return value;

        if (token != JsonToken.START_ARRAY) {
            if (listOrString && token == JsonToken.VALUE_STRING) value.add(parser.getValueAsString());
            else if (token != null && token.isStructStart()) parser.skipChildren();
            return value;
        }

        List<Object> buffer = new ArrayList<>();
        JsonToken current;
        while ((current = parser.nextToken()) != null && current != JsonToken.END_ARRAY) {
            if (current == JsonToken.VALUE_NULL) continue;

            Object object = readElement(parser, context);
            if (object != null) buffer.add(object);
        }

        if (!buffer.isEmpty()) value.addAll(buffer);
        return value;
    }

    private Object readElement(JsonParser parser, DeserializationContext context) throws JacksonException {
        return elementDeserializer != null ? elementDeserializer.deserialize(parser, context)
            : context.readValue(parser, Object.class);
    }
}
