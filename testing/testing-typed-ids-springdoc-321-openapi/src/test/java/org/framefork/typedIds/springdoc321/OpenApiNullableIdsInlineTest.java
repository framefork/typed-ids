package org.framefork.typedIds.springdoc321;

import io.swagger.v3.oas.annotations.media.Schema;
import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntityId;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntityId;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * An inline typed id is nullable exactly where the raw type is: the document of the operation with typed ids equals the one with {@code Long} and {@code UUID},
 * except for the description and the length that only typed ids have.
 */
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = {
        "framefork.typed-ids.openapi.as-ref=false",
        "springdoc.api-docs.path=/api-docs",
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
@Import({OpenApiNullableIdsInlineTest.RawController.class, OpenApiNullableIdsInlineTest.IdController.class})
class OpenApiNullableIdsInlineTest
{

    private static final JsonMapper JSON_MAPPER = new JsonMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void openApi31() throws Exception
    {
        var document = openApiDocument(mockMvc, "3.1");
        assertIdsEqualRawTypes(document);

        assertThat(parameterSchema(document, "param").path("type")).isEqualTo(json("['integer', 'null']"));
        assertThat(parameterSchema(document, "objectUuid").path("type")).isEqualTo(json("['string', 'null']"));
        assertThat(parameterSchema(document, "objectPlain").path("type")).isEqualTo(json("'integer'"));
        assertThat(bodyProperty(document, "declaration").path("type")).isEqualTo(json("['integer', 'null']"));
        assertThat(bodyProperty(document, "plain").path("type")).isEqualTo(json("'integer'"));
    }

    @Nested
    @TestPropertySource(properties = "springdoc.api-docs.version=openapi_3_0")
    class OpenApi30
    {

        @Autowired
        private MockMvc nestedMockMvc;

        @Test
        public void openApi30() throws Exception
        {
            var document = openApiDocument(nestedMockMvc, "3.0");
            assertIdsEqualRawTypes(document);

            assertThat(parameterSchema(document, "param").path("nullable").asBoolean()).isTrue();
            assertThat(parameterSchema(document, "objectUuid").path("nullable").asBoolean()).isTrue();
            assertThat(parameterSchema(document, "objectPlain").has("nullable")).isFalse();
            assertThat(bodyProperty(document, "declaration").path("nullable").asBoolean()).isTrue();
            assertThat(bodyProperty(document, "plain").has("nullable")).isFalse();
        }

    }

    /**
     * The customizer makes a property nullable that swagger-core may have made nullable already.
     */
    @Nested
    @TestPropertySource(properties = "springdoc.model-converters.java-nullable-property-customizer.enabled=true")
    class WithNullableCustomizer
    {

        @Autowired
        private MockMvc nestedMockMvc;

        @Test
        public void nullIsListedOnce() throws Exception
        {
            var document = openApiDocument(nestedMockMvc, "3.1");
            assertIdsEqualRawTypes(document);

            assertThat(bodyProperty(document, "typeUse").path("type")).isEqualTo(json("['integer', 'null']"));
            assertThat(bodyProperty(document, "declaration").path("type")).isEqualTo(json("['integer', 'null']"));
            assertThat(bodyProperty(document, "plain").path("type")).isEqualTo(json("'integer'"));
        }

    }

    private static JsonNode openApiDocument(final MockMvc mockMvc, final String version) throws Exception
    {
        var document = JSON_MAPPER.readTree(mockMvc.perform(get("/api-docs")).andReturn().getResponse().getContentAsString());
        assertThat(document.path("openapi").asString()).startsWith(version);
        return document;
    }

    private static void assertIdsEqualRawTypes(final JsonNode document)
    {
        for (var operation : List.of("params", "body", "value")) {
            var raw = document.path("paths").path("/raw/" + operation).path("post");
            assertThat(raw.isMissingNode()).isFalse();
            assertThat(comparable(document.path("paths").path("/id/" + operation).path("post"))).as(operation).isEqualTo(comparable(raw));
        }

        var schemas = document.path("components").path("schemas");
        assertThat(schemas.has("RawBody")).isTrue();
        assertThat(comparable(schemas.path("IdBody"))).isEqualTo(comparable(schemas.path("RawBody")));
    }

    private static JsonNode comparable(final JsonNode node)
    {
        var copy = JSON_MAPPER.readTree(node.toString().replace("RawBody", "IdBody").replace("raw-controller", "id-controller"));
        removeWhatOnlyTypedIdsHave(copy);
        return copy;
    }

    private static void removeWhatOnlyTypedIdsHave(final JsonNode node)
    {
        if (node instanceof ObjectNode object) {
            object.remove("operationId");
            if (object.path("description").asString("").startsWith("ID of type ")) {
                object.remove(List.of("description", "minLength", "maxLength"));
            }
        }
        node.forEach(OpenApiNullableIdsInlineTest::removeWhatOnlyTypedIdsHave);
    }

    private static JsonNode parameterSchema(final JsonNode document, final String name)
    {
        for (var parameter : document.path("paths").path("/id/params").path("post").path("parameters")) {
            if (name.equals(parameter.path("name").asString())) {
                return parameter.path("schema");
            }
        }
        throw new AssertionError("No parameter " + name);
    }

    private static JsonNode bodyProperty(final JsonNode document, final String name)
    {
        return document.path("components").path("schemas").path("IdBody").path("properties").path(name);
    }

    private static JsonNode json(final String singleQuotedJson)
    {
        return JSON_MAPPER.readTree(singleQuotedJson.replace('\'', '"'));
    }

    @RestController
    static class RawController
    {

        @PostMapping("/raw/params")
        public void params(
            @RequestParam(required = false) @Nullable final Long param,
            @RequestParam(required = false) @Declared.Nullable final UUID declaredParam,
            @RequestParam final Long plainParam,
            @RequestParam(required = false) @Nullable final List<Long> list,
            @RequestParam final List<@Nullable Long> nullableItems,
            @ParameterObject final RawFilter filter,
            @ParameterObject final RawBean bean
        )
        {
        }

        @PostMapping("/raw/body")
        public RawBody body(@RequestBody final RawBody body)
        {
            return body;
        }

        @PostMapping("/raw/value")
        @Nullable
        public Long value(@RequestBody(required = false) @Nullable final Long value)
        {
            return value;
        }

    }

    @RestController
    static class IdController
    {

        @PostMapping("/id/params")
        public void params(
            @RequestParam(required = false) @Nullable final BigIntAppGeneratedExplicitMappingEntityId param,
            @RequestParam(required = false) @Declared.Nullable final UuidAppGeneratedExplicitMappingEntityId declaredParam,
            @RequestParam final BigIntAppGeneratedExplicitMappingEntityId plainParam,
            @RequestParam(required = false) @Nullable final List<BigIntAppGeneratedExplicitMappingEntityId> list,
            @RequestParam final List<@Nullable BigIntAppGeneratedExplicitMappingEntityId> nullableItems,
            @ParameterObject final IdFilter filter,
            @ParameterObject final IdBean bean
        )
        {
        }

        @PostMapping("/id/body")
        public IdBody body(@RequestBody final IdBody body)
        {
            return body;
        }

        @PostMapping("/id/value")
        @Nullable
        public BigIntAppGeneratedExplicitMappingEntityId value(@RequestBody(required = false) @Nullable final BigIntAppGeneratedExplicitMappingEntityId value)
        {
            return value;
        }

    }

    record RawFilter(@Nullable Long objectId, @Nullable UUID objectUuid, @Declared.Nullable Long objectDeclared, Long objectPlain, @Schema(nullable = true) UUID objectSchema)
    {

    }

    record IdFilter(
        @Nullable BigIntAppGeneratedExplicitMappingEntityId objectId,
        @Nullable UuidAppGeneratedExplicitMappingEntityId objectUuid,
        @Declared.Nullable BigIntAppGeneratedExplicitMappingEntityId objectDeclared,
        BigIntAppGeneratedExplicitMappingEntityId objectPlain,
        @Schema(nullable = true) UuidAppGeneratedExplicitMappingEntityId objectSchema
    )
    {

    }

    record RawBody(
        @Nullable Long typeUse,
        @Declared.Nullable Long declaration,
        Long plain,
        @Schema(nullable = true) UUID schema,
        @Declared.Nullable UUID uuid,
        List<@Nullable Long> nullableItems,
        @Declared.Nullable List<Long> nullableList
    )
    {

    }

    record IdBody(
        @Nullable BigIntAppGeneratedExplicitMappingEntityId typeUse,
        @Declared.Nullable BigIntAppGeneratedExplicitMappingEntityId declaration,
        BigIntAppGeneratedExplicitMappingEntityId plain,
        @Schema(nullable = true) UuidAppGeneratedExplicitMappingEntityId schema,
        @Declared.Nullable UuidAppGeneratedExplicitMappingEntityId uuid,
        List<@Nullable BigIntAppGeneratedExplicitMappingEntityId> nullableItems,
        @Declared.Nullable List<BigIntAppGeneratedExplicitMappingEntityId> nullableList
    )
    {

    }

    static class RawBean
    {

        @Nullable
        private Long beanId;

        @Nullable
        public Long getBeanId()
        {
            return beanId;
        }

        public void setBeanId(@Nullable final Long beanId)
        {
            this.beanId = beanId;
        }

    }

    static class IdBean
    {

        @Nullable
        private BigIntAppGeneratedExplicitMappingEntityId beanId;

        @Nullable
        public BigIntAppGeneratedExplicitMappingEntityId getBeanId()
        {
            return beanId;
        }

        public void setBeanId(@Nullable final BigIntAppGeneratedExplicitMappingEntityId beanId)
        {
            this.beanId = beanId;
        }

    }

    static final class Declared
    {

        /**
         * A declaration annotation, like the ones of JSR-305 and older Spring versions. JSpecify's is a type annotation.
         */
        @Retention(RetentionPolicy.RUNTIME)
        @Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
        @interface Nullable
        {

        }

    }

}
