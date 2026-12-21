package org.framefork.typedIds.springdoc321;

import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntityId;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntityId;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * springdoc's opt-in {@code @Nullable} customizer cannot put nullability on a {@code $ref}, so it wraps the {@code $ref} of a nullable typed id.
 * The wrapper must keep pointing to the typed-id schema, and the shared typed-id schema itself must not become nullable.
 */
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = {
        "framefork.typed-ids.openapi.as-ref=true",
        "springdoc.model-converters.java-nullable-property-customizer.enabled=true",
        "springdoc.api-docs.path=/api-docs",
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
class OpenApiNullableIdsAsRefsTest
{

    private static final String UUID_ID_REF = "#/components/schemas/" + UuidAppGeneratedExplicitMappingEntityId.class.getSimpleName();
    private static final String BIGINT_ID_REF = "#/components/schemas/" + BigIntAppGeneratedExplicitMappingEntityId.class.getSimpleName();

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void openApi31WrapsTheRefInOneOfWithNull() throws Exception
    {
        var document = openApiDocument(mockMvc);
        assertThat(document.path("openapi").asString()).startsWith("3.1");

        var properties = nullableIdsProperties(document);
        assertThat(properties.path("uuidId")).isEqualTo(oneOfRefOrNull(UUID_ID_REF));
        assertThat(properties.path("bigIntId")).isEqualTo(oneOfRefOrNull(BIGINT_ID_REF));
        assertThat(properties.path("nonNullUuidId")).isEqualTo(ref(UUID_ID_REF));
        assertIdSchemasAreNotNullable(document);
    }

    @Nested
    @TestPropertySource(properties = "springdoc.api-docs.version=openapi_3_0")
    class OpenApi30
    {

        @Autowired
        private MockMvc openApi30MockMvc;

        @Test
        public void openApi30WrapsTheRefInNullableAllOf() throws Exception
        {
            var document = openApiDocument(openApi30MockMvc);
            assertThat(document.path("openapi").asString()).startsWith("3.0");

            var properties = nullableIdsProperties(document);
            assertThat(properties.path("uuidId")).isEqualTo(nullableAllOfRef(UUID_ID_REF));
            assertThat(properties.path("bigIntId")).isEqualTo(nullableAllOfRef(BIGINT_ID_REF));
            assertThat(properties.path("nonNullUuidId")).isEqualTo(ref(UUID_ID_REF));
            assertIdSchemasAreNotNullable(document);
        }

    }

    private static JsonNode openApiDocument(final MockMvc mockMvc) throws Exception
    {
        return new JsonMapper().readTree(mockMvc.perform(get("/api-docs")).andReturn().getResponse().getContentAsString());
    }

    private static JsonNode nullableIdsProperties(final JsonNode document)
    {
        return document.path("components").path("schemas").path("NullableIdsResponse").path("properties");
    }

    private static void assertIdSchemasAreNotNullable(final JsonNode document)
    {
        var schemas = document.path("components").path("schemas");

        var uuidId = schemas.path(UuidAppGeneratedExplicitMappingEntityId.class.getSimpleName());
        assertThat(uuidId.path("type").asString()).isEqualTo("string");
        assertThat(uuidId.has("nullable")).isFalse();

        var bigIntId = schemas.path(BigIntAppGeneratedExplicitMappingEntityId.class.getSimpleName());
        assertThat(bigIntId.path("type").asString()).isEqualTo("integer");
        assertThat(bigIntId.has("nullable")).isFalse();
    }

    private static JsonNode ref(final String ref)
    {
        return json("{'$ref': '" + ref + "'}");
    }

    private static JsonNode oneOfRefOrNull(final String ref)
    {
        return json("{'oneOf': [{'$ref': '" + ref + "'}, {'type': 'null'}]}");
    }

    private static JsonNode nullableAllOfRef(final String ref)
    {
        return json("{'nullable': true, 'allOf': [{'$ref': '" + ref + "'}]}");
    }

    private static JsonNode json(final String singleQuotedJson)
    {
        return new JsonMapper().readTree(singleQuotedJson.replace('\'', '"'));
    }

}
