package com.zfettostudios.zfuctone.file.deserializer;

import lombok.RequiredArgsConstructor;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@RequiredArgsConstructor
public class SetDeserializer extends ValueDeserializer<Set<Object>> {
    private final ValueDeserializer<Object> elementDeserializer;

    public SetDeserializer() {
        this(null);
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType setType = property != null ? property.getType() : context.getContextualType();
        if (setType != null) {
            JavaType elementType = setType.containedType(0);

            if (elementType != null)
                return new SetDeserializer(context.findContextualValueDeserializer(elementType, property));
        }

        return this;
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
    public Set<Object> getAbsentValue(DeserializationContext context) {
        return new CopyOnWriteArraySet<>();
    }

    @Override
    public Set<Object> getNullValue(DeserializationContext context) {
        return new CopyOnWriteArraySet<>();
    }

    @Override
    public Set<Object> deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() == JsonToken.VALUE_NULL) return new CopyOnWriteArraySet<>();

        return deserialize(parser, context, new CopyOnWriteArraySet<>());
    }

    @Override
    public Set<Object> deserialize(JsonParser parser, DeserializationContext context, Set<Object> intoValue) throws JacksonException {
        if (intoValue == null) {
            intoValue = new CopyOnWriteArraySet<>();
        } else {
            try {
                intoValue.clear();
            } catch (UnsupportedOperationException e) {
                intoValue = new CopyOnWriteArraySet<>();
            }
        }

        if (parser.currentToken() == JsonToken.VALUE_NULL) return intoValue;

        if (!parser.isExpectedStartArrayToken()) {
            Object value = readElement(parser, context);
            if (value != null) intoValue.add(value);
            return intoValue;
        }

        Set<Object> buffer = new CopyOnWriteArraySet<>();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            if (parser.currentToken() == JsonToken.VALUE_NULL) continue;

            Object value = readElement(parser, context);
            if (value != null) buffer.add(value);
        }

        if (!buffer.isEmpty()) intoValue.addAll(buffer);
        return intoValue;
    }

    private Object readElement(JsonParser parser, DeserializationContext context) throws JacksonException {
        return elementDeserializer != null
            ? elementDeserializer.deserialize(parser, context)
            : context.readValue(parser, Object.class);
    }
}
