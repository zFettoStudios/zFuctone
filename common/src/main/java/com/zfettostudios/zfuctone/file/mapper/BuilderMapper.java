package com.zfettostudios.zfuctone.file.mapper;

import lombok.experimental.UtilityClass;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.zfettostudios.zfuctone.file.deserializer.ActionDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.BooleanDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.ConditionDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.DestinationDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.ListDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.MapDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.SetDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.StringDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.SubCommandDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.TimeUnitDeserializer;
import com.zfettostudios.zfuctone.file.deserializer.ValueStringDeserializer;
import com.zfettostudios.zfuctone.file.handler.LoggingProblemHandler;
import com.zfettostudios.zfuctone.file.serializer.ActionSerializer;
import com.zfettostudios.zfuctone.file.serializer.ConditionSerializer;
import com.zfettostudios.zfuctone.file.serializer.DestinationSerializer;
import com.zfettostudios.zfuctone.file.serializer.ListSerializer;
import com.zfettostudios.zfuctone.file.serializer.TimeUnitSerializer;
import com.zfettostudios.zfuctone.file.serializer.ValueStringSerializer;
import com.zfettostudios.zfuctone.model.config.Config;
import com.zfettostudios.zfuctone.model.config.IntegrationConfig;
import com.zfettostudios.zfuctone.model.config.MessageConfig;
import com.zfettostudios.zfuctone.model.config.PermissionConfig;
import com.zfettostudios.zfuctone.model.config.PlaceholderConfig;
import com.zfettostudios.zfuctone.model.config.localization.Localization;
import com.zfettostudios.zfuctone.model.value.condition.Condition;
import com.zfettostudios.zfuctone.model.value.action.Action;
import com.zfettostudios.zfuctone.model.value.command.sub.SubCommand;
import com.zfettostudios.zfuctone.model.value.destination.Destination;
import com.zfettostudios.zfuctone.model.value.text.ValueString;
import com.zfettostudios.zjtime.TimeUnit;
import org.snakeyaml.engine.v2.api.LoadSettings;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.cfg.MapperBuilder;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.dataformat.toml.TomlFactory;
import tools.jackson.dataformat.toml.TomlMapper;
import tools.jackson.dataformat.yaml.YAMLFactory;
import tools.jackson.dataformat.yaml.YAMLMapper;
import tools.jackson.dataformat.yaml.YAMLWriteFeature;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@UtilityClass
public class BuilderMapper {
    private final LoggingProblemHandler PROBLEM_HANDLER = new LoggingProblemHandler();
    private final SimpleModule MODULE;
    private final String PACKAGE_PATH = Config.class.getPackage().getName();
    private final List<Class<?>> CONFIG_ROOTS;
    private final List<Class<?>> EMPTY_ON_NULL_CONTENT;

    static {
        MODULE = new SimpleModule()
            .addDeserializer(String.class, new StringDeserializer())
            .addDeserializer(Boolean.class, new BooleanDeserializer())
            .addDeserializer(boolean.class, new BooleanDeserializer())
            .addDeserializer(TimeUnit.class, new TimeUnitDeserializer())
            .addDeserializer(List.class, new ListDeserializer())
            .addDeserializer(Set.class, new SetDeserializer())
            .addDeserializer(Map.class, new MapDeserializer())
            .addDeserializer(Action.class, new ActionDeserializer())
            .addDeserializer(Destination.class, new DestinationDeserializer())
            .addDeserializer(SubCommand.class, new SubCommandDeserializer())
            .addDeserializer(Condition.class, new ConditionDeserializer())
            .addDeserializer(ValueString.class, new ValueStringDeserializer())

            .addSerializer(TimeUnit.class, new TimeUnitSerializer())
            .addSerializer(Destination.class, new DestinationSerializer())
            .addSerializer(Action.class, new ActionSerializer())
            .addSerializer(Condition.class, new ConditionSerializer())
            .addSerializer(List.class, new ListSerializer())
            .addSerializer(ValueString.class, new ValueStringSerializer());

        CONFIG_ROOTS = List.of(
            Config.class,
            IntegrationConfig.class,
            MessageConfig.class,
            PermissionConfig.class,
            PlaceholderConfig.class,
            Localization.class
        );

        EMPTY_ON_NULL_CONTENT = List.of(
            String.class,
            Collection.class,
            List.class,
            Set.class,
            Map.class
        );
    }

    public TomlMapper buildTomlMapper() {
        TomlMapper.Builder builder = TomlMapper.builder(TomlFactory.builder().build());
        applyCommonSettings(builder);

        return builder.build();
    }

    public JsonMapper buildJsonMapper() {
        JsonMapper.Builder builder = JsonMapper.builder(JsonFactory.builder().build());
        applyCommonSettings(builder);

        return builder.build();
    }

    public YAMLMapper buildYamlMapper() {
        YAMLMapper.Builder builder = YAMLMapper.builder(YAMLFactory.builder()
                .loadSettings(LoadSettings.builder()
                    .setBufferSize(8192)
                    .setAllowDuplicateKeys(true)
                    .build())
                .build())
            .disable(YAMLWriteFeature.SPLIT_LINES)
            .disable(YAMLWriteFeature.WRITE_DOC_START_MARKER)
            .disable(YAMLWriteFeature.USE_NATIVE_TYPE_ID);

        applyCommonSettings(builder);

        return builder.build();
    }

    private void applyCommonSettings(MapperBuilder<?, ?> builder) {
        builder
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
            .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
            .enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(MapperFeature.ALLOW_FINAL_FIELDS_AS_MUTATORS)
            .disable(EnumFeature.READ_ENUMS_USING_TO_STRING)
            .disable(EnumFeature.WRITE_ENUMS_USING_TO_STRING)
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .disable(MapperFeature.DETECT_PARAMETER_NAMES)
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .changeDefaultPropertyInclusion(_ -> JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
            .changeDefaultNullHandling(_ -> JsonSetter.Value.forValueNulls(Nulls.SKIP))
            .changeDefaultVisibility(vc -> vc.withVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY))
            .addHandler(PROBLEM_HANDLER)
            .addModule(MODULE);

        for (Class<?> type : EMPTY_ON_NULL_CONTENT) {
            builder.withConfigOverride(type, override ->
                override.setNullHandling(JsonSetter.Value.forContentNulls(Nulls.AS_EMPTY)));
        }

        Set<Class<?>> visited = new HashSet<>();
        for (Class<?> root : CONFIG_ROOTS) enableMerge(builder, root, visited);
    }

    private static void enableMerge(MapperBuilder<?, ?> builder, Class<?> type, Set<Class<?>> visited) {
        if (type == null || !type.getName().startsWith(PACKAGE_PATH) || !visited.add(type)) return;

        if (!type.isEnum() && !type.isInterface())
            builder.withConfigOverride(type, override -> override.setMergeable(true));

        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;

            collectTypes(field.getGenericType()).forEach(candidate ->
                enableMerge(builder, candidate, visited));
        }

        enableMerge(builder, type.getSuperclass(), visited);
    }

    private static Set<Class<?>> collectTypes(Type genericType) {
        Set<Class<?>> result = new HashSet<>();
        if (genericType instanceof Class<?> type) result.add(type);
        else if (genericType instanceof ParameterizedType parameterized) {
            if (parameterized.getRawType() instanceof Class<?> rawClass) result.add(rawClass);

            for (Type arg : parameterized.getActualTypeArguments()) result.addAll(collectTypes(arg));
        }
        else if (genericType instanceof WildcardType wildcard)
            for (Type bound : wildcard.getUpperBounds()) result.addAll(collectTypes(bound));

        return result;
    }
}
