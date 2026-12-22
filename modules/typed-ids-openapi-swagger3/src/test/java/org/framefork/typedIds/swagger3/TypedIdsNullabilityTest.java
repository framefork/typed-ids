package org.framefork.typedIds.swagger3;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.core.util.Json31;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import org.framefork.typedIds.swagger3.bigint.BigIntAppGeneratedExplicitMappingEntity;
import org.framefork.typedIds.swagger3.uuid.UuidAppGeneratedExplicitMappingEntity;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * swagger-core decides the nullability of the types that it resolves itself. The tests compare each typed id with a raw type declared the same way.
 */
class TypedIdsNullabilityTest
{

    @BeforeEach
    void setUp()
    {
        ModelConverters.reset();
        TypedIdsModelConverter.idsAsRef = false;
    }

    @AfterEach
    void tearDown()
    {
        TypedIdsModelConverter.idsAsRef = true;
        ModelConverters.reset();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void aTypedIdIsNullableExactlyWhereTheRawTypeIs(final boolean openapi31)
    {
        var rawFields = nullability(RawFields.class, openapi31);
        assertThat(rawFields)
            .containsEntry("declaration", "null")
            .containsEntry("schemaNullable", "null")
            .containsEntry("schemaItems", "[null]")
            .containsEntry("uuidSchema", "null")
            .containsEntry("typeUse", ""); // Jackson does not hand a TYPE_USE annotation of a property to swagger-core

        assertThat(nullability(IdFields.class, openapi31)).isEqualTo(rawFields);
        assertThat(nullability(IdGetters.class, openapi31)).isEqualTo(nullability(RawGetters.class, openapi31)).containsEntry("declaration", "null");
        assertThat(nullability(IdRecord.class, openapi31)).isEqualTo(nullability(RawRecord.class, openapi31)).containsEntry("declaration", "null");
    }

    @Test
    void nullabilityIsWrittenInTheFormOfTheOpenApiVersion()
    {
        var description = "ID of type BigIntAppGeneratedExplicitMappingEntity_Id";

        var openApi30 = properties(IdRecord.class, false);
        assertThat(openApi30.path("declaration")).isEqualTo(json("{'type': 'integer', 'format': 'int64', 'nullable': true, 'description': '" + description + "'}"));
        assertThat(openApi30.path("plain")).isEqualTo(json("{'type': 'integer', 'format': 'int64', 'description': '" + description + "'}"));

        var openApi31 = properties(IdRecord.class, true);
        assertThat(openApi31.path("declaration")).isEqualTo(json("{'type': ['integer', 'null'], 'format': 'int64', 'description': '" + description + "'}"));
        assertThat(openApi31.path("plain")).isEqualTo(json("{'type': 'integer', 'format': 'int64', 'description': '" + description + "'}"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void aNullableUseDoesNotChangeOtherUsesOfTheSameIdClass(final boolean openapi31)
    {
        assertThat(nullability(NullableFirst.class, openapi31)).isEqualTo(Map.of("first", "null", "second", ""));
        assertThat(nullability(NullableSecond.class, openapi31)).isEqualTo(Map.of("first", "", "second", "null"));
        assertThat(nullability(NullableFirst.class, openapi31)).isEqualTo(Map.of("first", "null", "second", ""));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void theLookupOfTheRawTypeAddsNoModelsToTheDocument(final boolean openapi31)
    {
        var annotations = ImplementationHolder.class.getDeclaredFields()[0].getAnnotations();
        var resolved = ModelConverters.getInstance(openapi31)
            .readAllAsResolvedSchema(new AnnotatedType(BigIntAppGeneratedExplicitMappingEntity.Id.class).ctxAnnotations(annotations));

        assertThat(resolved.schema.getNullable()).isNull();
        assertThat(resolved.referencedSchemas).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void referencedIdSchemasStayAsTheyAre(final boolean openapi31)
    {
        TypedIdsModelConverter.idsAsRef = true;

        var schemas = schemas(IdRecord.class, openapi31);
        var ref = json("{'$ref': '#/components/schemas/BigIntAppGeneratedExplicitMappingEntity_Id'}");
        assertThat(schemas.path("IdRecord").path("properties").path("declaration")).isEqualTo(ref);
        assertThat(schemas.path("IdRecord").path("properties").path("plain")).isEqualTo(ref);
        assertThat(nullability(schemas.path("BigIntAppGeneratedExplicitMappingEntity_Id"))).isEmpty();
    }

    /**
     * Describes where each property allows {@code null}: {@code null} for the value itself, brackets for the items of a list or the values of a map.
     */
    private static Map<String, String> nullability(final Class<?> type, final boolean openapi31)
    {
        var properties = properties(type, openapi31);
        var result = new TreeMap<String, String>();
        for (var name : properties.propertyNames()) {
            result.put(name, nullability(properties.path(name)));
        }
        assertThat(result).isNotEmpty();
        return result;
    }

    private static String nullability(final JsonNode schema)
    {
        var allowsNull = schema.path("nullable").asBoolean(false);
        for (var type : schema.path("type")) {
            allowsNull |= "null".equals(type.asString());
        }
        var result = allowsNull ? "null" : "";
        for (var nested : List.of("items", "additionalProperties")) {
            result += schema.has(nested) ? "[" + nullability(schema.path(nested)) + "]" : "";
        }
        return result;
    }

    private static JsonNode properties(final Class<?> type, final boolean openapi31)
    {
        return schemas(type, openapi31).path(type.getSimpleName()).path("properties");
    }

    private static JsonNode schemas(final Class<?> type, final boolean openapi31)
    {
        var schemas = ModelConverters.getInstance(openapi31).readAll(type);
        var mapper = openapi31 ? Json31.mapper() : Json.mapper();
        return new JsonMapper().readTree(mapper.writeValueAsString(schemas));
    }

    private static JsonNode json(final String singleQuotedJson)
    {
        return new JsonMapper().readTree(singleQuotedJson.replace('\'', '"'));
    }

    static class IdFields
    {
        public BigIntAppGeneratedExplicitMappingEntity.Id plain;
        public BigIntAppGeneratedExplicitMappingEntity.@Nullable Id typeUse;
        @Declared.Nullable
        public BigIntAppGeneratedExplicitMappingEntity.Id declaration;
        @Schema(nullable = true)
        public BigIntAppGeneratedExplicitMappingEntity.Id schemaNullable;
        @Schema(description = "described")
        public BigIntAppGeneratedExplicitMappingEntity.@Nullable Id describedNullable;
        @Schema(description = "described")
        public BigIntAppGeneratedExplicitMappingEntity.Id described;
        @Schema(nullable = true)
        public BigIntAppGeneratedExplicitMappingEntity.@Nullable Id both;
        @Schema(types = {"integer", "null"})
        public BigIntAppGeneratedExplicitMappingEntity.Id schemaTypes;
        @Schema(type = "string")
        public BigIntAppGeneratedExplicitMappingEntity.@Nullable Id schemaType;
        public List<BigIntAppGeneratedExplicitMappingEntity.@Nullable Id> nullableItems;
        public @Nullable List<BigIntAppGeneratedExplicitMappingEntity.Id> nullableList;
        @ArraySchema(schema = @Schema(nullable = true))
        public List<BigIntAppGeneratedExplicitMappingEntity.Id> schemaItems;
        public BigIntAppGeneratedExplicitMappingEntity.@Nullable Id[] array;
        public @Nullable Map<String, BigIntAppGeneratedExplicitMappingEntity.@Nullable Id> map;
        public Optional<BigIntAppGeneratedExplicitMappingEntity.Id> optional;
        public UuidAppGeneratedExplicitMappingEntity.@Nullable Id uuidNullable;
        public UuidAppGeneratedExplicitMappingEntity.Id uuidPlain;
        @Schema(nullable = true)
        public UuidAppGeneratedExplicitMappingEntity.Id uuidSchema;
    }

    static class RawFields
    {
        public Long plain;
        public @Nullable Long typeUse;
        @Declared.Nullable
        public Long declaration;
        @Schema(nullable = true)
        public Long schemaNullable;
        @Schema(description = "described")
        public @Nullable Long describedNullable;
        @Schema(description = "described")
        public Long described;
        @Schema(nullable = true)
        public @Nullable Long both;
        @Schema(types = {"integer", "null"})
        public Long schemaTypes;
        @Schema(type = "string")
        public @Nullable Long schemaType;
        public List<@Nullable Long> nullableItems;
        public @Nullable List<Long> nullableList;
        @ArraySchema(schema = @Schema(nullable = true))
        public List<Long> schemaItems;
        public @Nullable Long[] array;
        public @Nullable Map<String, @Nullable Long> map;
        public Optional<Long> optional;
        public @Nullable UUID uuidNullable;
        public UUID uuidPlain;
        @Schema(nullable = true)
        public UUID uuidSchema;
    }

    interface IdGetters
    {
        BigIntAppGeneratedExplicitMappingEntity.@Nullable Id getTypeUse();

        @Declared.Nullable
        BigIntAppGeneratedExplicitMappingEntity.Id getDeclaration();

        BigIntAppGeneratedExplicitMappingEntity.Id getPlain();
    }

    interface RawGetters
    {
        @Nullable
        Long getTypeUse();

        @Declared.Nullable
        Long getDeclaration();

        Long getPlain();
    }

    @NullMarked
    record IdRecord(
        BigIntAppGeneratedExplicitMappingEntity.@Nullable Id typeUse,
        @Declared.Nullable BigIntAppGeneratedExplicitMappingEntity.Id declaration,
        BigIntAppGeneratedExplicitMappingEntity.Id plain
    )
    {
    }

    @NullMarked
    record RawRecord(@Nullable Long typeUse, @Declared.Nullable Long declaration, Long plain)
    {
    }

    record NullableFirst(@Declared.Nullable BigIntAppGeneratedExplicitMappingEntity.Id first, BigIntAppGeneratedExplicitMappingEntity.Id second)
    {
    }

    record NullableSecond(BigIntAppGeneratedExplicitMappingEntity.Id first, @Declared.Nullable BigIntAppGeneratedExplicitMappingEntity.Id second)
    {
    }

    static class ImplementationHolder
    {
        @Schema(implementation = RawRecord.class)
        public BigIntAppGeneratedExplicitMappingEntity.Id id;
    }

    static final class Declared
    {
        @Retention(RetentionPolicy.RUNTIME)
        @Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
        @interface Nullable
        {
        }
    }

}
