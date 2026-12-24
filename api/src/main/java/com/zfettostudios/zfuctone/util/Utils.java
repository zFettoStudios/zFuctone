package com.zfettostudios.zfuctone.util;

import com.zfettostudios.zfuctone.ZFuctone;
import com.zfettostudios.zfuctone.annotation.config.FilePath;
import com.zfettostudios.zfuctone.annotation.config.LocaleName;
import com.zfettostudios.zfuctone.exception.AnnotationNotFoundException;
import com.zfettostudios.zfuctone.model.constant.EmptyConstant;
import com.zfettostudios.zfuctone.resolver.ReflectionResolver;
import com.zfettostudios.zfuctone.util.lazy.LazyInstance;
import com.zfettostudios.zfuctone.annotation.NonNull;
import com.zfettostudios.zfuctone.annotation.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

import lombok.experimental.UtilityClass;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class Utils {
    private final LazyInstance<ReflectionResolver> reflectionResolver = LazyInstance.build(ReflectionResolver.class,
        ZFuctone::reflectionResolver);

    public <E extends Enum<E>> E parseEnumOrDefault(@Nullable JsonNode node, @NonNull DeserializationContext context,
                                                     @NonNull Class<E> enumClass, @NonNull E fallback) {
        requireNonNull(context, "context");
        requireNonNull(enumClass, "enumClass");
        requireNonNull(fallback, "fallback");

        if (node == null || node.isMissingNode() || node.isNull()) return fallback;

        E value = null;

        try {
            value = context.readTreeAsValue(node, enumClass);
        } catch (JacksonException _) {
        }

        return value != null ? value : fallback;
    }

    public static <T> @NonNull T requireNonNull(@Nullable T object, @NonNull String name) {
        if (name == null) throw new NullPointerException("argument name was passed as null");
        if (object == null) throw new NullPointerException(format("argument {} was passed as null", name));

        return object;
    }

    public @NonNull String[] tailAfter(@NonNull List<String> aliases, int index) {
        requireNonNull(aliases, "aliases");
        if (index < 0) throw new IndexOutOfBoundsException("index: " + index);

        int start = index + 1;
        int size = aliases.size();
        if (size <= start) return new String[0];

        String[] slice = new String[size - start];
        for (int i = start; i < size; i++) slice[i - start] = aliases.get(i);

        return slice;
    }

    public @NonNull String format(@NonNull String format, @NonNull Object... arguments) {
        requireNonNull(format, "format");
        requireNonNull(arguments, "arguments");

        if (arguments.length == 0) return format;

        StringBuilder sb = new StringBuilder(format.length() + arguments.length * 16);
        int argIndex = 0;
        int searchFrom = 0;

        while (argIndex < arguments.length) {
            int placeholderIndex = format.indexOf("{}", searchFrom);
            if (placeholderIndex == -1) break;

            sb.append(format, searchFrom, placeholderIndex);
            sb.append(arguments[argIndex++]);
            searchFrom = placeholderIndex + 2;
        }

        sb.append(format, searchFrom, format.length());
        return sb.toString();
    }

    public @NonNull String getLocale(@NonNull Class<?> type) {
        requireNonNull(type, "type");

        String locale;

        try {
            locale = reflectionResolver.get().getAnnotation(LocaleName.class, type).value();
        } catch (AnnotationNotFoundException _) {
            try {
                locale = reflectionResolver.get().getAnnotation(FilePath.class, type).path();
            } catch (AnnotationNotFoundException _) {
                throw new AnnotationNotFoundException(type, LocaleName.class);
            }
        }

        return locale;
    }

    public @NonNull String[] resolvePath(@NonNull String path) {
        requireNonNull(path, "path");

        int length = path.length();
        if (length == 0) return EmptyConstant.ARRAY_STRING;

        if (path.indexOf('[') < 0) return splitByDotFast(path, length);

        String[] result = new String[4];
        int size = 0;
        int start = 0;
        int i = 0;

        while (i < length) {
            char ch = path.charAt(i);
            if (ch == '[') {
                int closeIdx = path.indexOf(']', i + 1);
                if (closeIdx > i) {
                    if (i > start) result = append(result, size++, path.substring(start, i));

                    if (closeIdx > i + 1) result = append(result, size++, path.substring(i + 1, closeIdx));

                    i = closeIdx + 1;

                    while (i < length && path.charAt(i) == '.') i++;

                    start = i;
                    continue;
                }
            }
            else if (ch == '.') {
                if (i > start) result = append(result, size++, path.substring(start, i));

                while (i + 1 < length && path.charAt(i + 1) == '.') i++;

                start = i + 1;
            }

            i++;
        }

        if (start < length) result = append(result, size++, path.substring(start, length));

        return size == 0 ? EmptyConstant.ARRAY_STRING
            : (size == result.length ? result : Arrays.copyOf(result, size));
    }

    public @NonNull String[] splitByDotFast(@NonNull String path, int length) {
        requireNonNull(path, "path");

        String[] result = new String[4];
        int size = 0;
        int start = 0;

        for (int i = 0; i < length; i++) {
            if (path.charAt(i) == '.') {
                if (i > start) result = append(result, size++, path.substring(start, i));

                start = i + 1;
            }
        }

        if (start < length) result = append(result, size++, path.substring(start, length));

        return size == 0 ? EmptyConstant.ARRAY_STRING
            : (size == result.length ? result : Arrays.copyOf(result, size));
    }

    public @NonNull String[] append(@NonNull String[] array, int index, @NonNull String value) {
        requireNonNull(array, "array");
        requireNonNull(value, "value");

        if (index == array.length) array = Arrays.copyOf(array, array.length << 1);

        array[index] = value;
        return array;
    }

    public @Nullable Object get(@NonNull String path, @NonNull Map<String, Object> map) {
        requireNonNull(path, "path");
        requireNonNull(map, "map");

        String[] segments = Utils.resolvePath(path);
        if (segments.length == 0) return null;

        Object current = map.get(segments[0]);
        for (int i = 1; i < segments.length; i++) {
            if (!(current instanceof Map<?, ?> receivedMap)) return null;

            current = receivedMap.get(segments[i]);
        }

        return current;
    }

    public void set(@NonNull String path, @NonNull Object value, @NonNull Map<String, Object> map) {
        requireNonNull(path, "path");
        requireNonNull(value, "value");
        requireNonNull(map, "map");

        String[] segments = Utils.resolvePath(path);
        if (segments.length == 0) return;

        Map<String, Object> current = map;
        for (int i = 0; i < segments.length - 1; i++) {
            Object next = current.get(segments[i]);
            if (next instanceof Map<?, ?> rawMap && Utils.isRightTypeMap(rawMap, String.class, Object.class))
                current = (Map<String, Object>) rawMap;
            else {
                Map<String, Object> created = new ConcurrentHashMap<>();
                current.put(segments[i], created);
                current = created;
            }
        }

        current.put(segments[segments.length - 1], value);
    }

    public boolean isRightTypeMap(@NonNull Map<?, ?> map, @NonNull Class<?> keyClass, @NonNull Class<?> valueClass) {
        requireNonNull(map, "map");
        requireNonNull(keyClass, "keyClass");
        requireNonNull(valueClass, "valueClass");

        if (map.isEmpty()) return true;

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            if (key == null || key.getClass() != keyClass) return false;

            Object value = entry.getValue();
            if (value == null || value.getClass() != valueClass) return false;
        }

        return true;
    }
}
