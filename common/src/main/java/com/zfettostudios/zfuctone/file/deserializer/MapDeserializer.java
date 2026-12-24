package com.zfettostudios.zfuctone.file.deserializer;

import lombok.RequiredArgsConstructor;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.DeserializationConfig;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.KeyDeserializer;
import tools.jackson.databind.ValueDeserializer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
public class MapDeserializer extends ValueDeserializer<Map<Object, Object>> {
    private final KeyDeserializer keyDeserializer;
    private final ValueDeserializer<Object> valueDeserializer;

    public MapDeserializer() {
        keyDeserializer = null;
        valueDeserializer = null;
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType mapType = property != null ? property.getType() : context.getContextualType();

        if (mapType != null) {
            JavaType keyType = mapType.containedType(0);
            JavaType valueType = mapType.containedType(1);

            KeyDeserializer keyDeserializer = keyType != null ? context.findKeyDeserializer(keyType, property) : null;
            ValueDeserializer<Object> valueDeserializer = valueType != null
                ? context.findContextualValueDeserializer(valueType, property) : null;

            return new MapDeserializer(keyDeserializer, valueDeserializer);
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
    public Map<Object, Object> getAbsentValue(DeserializationContext context) {
        return new ConcurrentHashMap<>();
    }

    @Override
    public Map<Object, Object> getNullValue(DeserializationContext context) {
        return new ConcurrentHashMap<>();
    }

    @Override
    public Map<Object, Object> deserialize(JsonParser parser, DeserializationContext context) throws JacksonException {
        if (parser.currentToken() == JsonToken.VALUE_NULL) return new ConcurrentHashMap<>();

        return deserialize(parser, context, new ConcurrentHashMap<>());
    }

    @Override
    public Map<Object, Object> deserialize(JsonParser parser, DeserializationContext context,
                                           Map<Object, Object> value) throws JacksonException {
        if (value == null) value = new ConcurrentHashMap<>();
        else {
            try {
                value.clear();
            } catch (UnsupportedOperationException e) {
                value = new ConcurrentHashMap<>();
            }
        }

        if (parser.currentToken() == JsonToken.VALUE_NULL) return value;

        if (!parser.isExpectedStartObjectToken()) {
            parser.skipChildren();
            return value;
        }

        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String rawKey = parser.currentName();
            parser.nextToken();

            Object key = keyDeserializer != null ? keyDeserializer.deserializeKey(rawKey, context) : rawKey;

            if (parser.currentToken() == JsonToken.VALUE_NULL) {
                Object receivedValue = valueDeserializer != null ? valueDeserializer.getNullValue(context) : null;
                if (receivedValue != null) value.put(key, receivedValue);

                continue;
            }

            Object object = valueDeserializer != null
                ? valueDeserializer.deserialize(parser, context)
                : context.readValue(parser, Object.class);
            value.put(key, object);
        }

        return value;
    }
}
