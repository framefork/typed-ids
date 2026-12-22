package org.framefork.typedIds.springdoc321;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * SpringDoc expands a {@code @ParameterObject} into one query parameter per field, and decides by its own simple-type list which fields stay a single
 * parameter. Typed ids must stay a single parameter with the typed-id schema, like {@code page}.
 */
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = {
        "framefork.typed-ids.openapi.as-ref=false",
        "springdoc.api-docs.path=/api-docs",
        // its own application context: TypedIdsModelConverter.idsAsRef is static, so a context shared with OpenApiSchemaIdsInlineTest
        // would render that test's document with whatever a test class in between set it to
        "spring.application.name=openapi-parameter-object-test",
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
class OpenApiParameterObjectTest
{

    private final JsonMapper jsonMapper = new JsonMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void typedIdFieldsOfAParameterObjectAreQueryParameters() throws Exception
    {
        var openApiFullRaw = mockMvc.perform(get("/api-docs"))
            .andReturn()
            .getResponse()
            .getContentAsString();

        var parameters = jsonMapper.readTree(openApiFullRaw).path("paths").path("/api/filter").path("get").path("parameters");
        var names = new ArrayList<String>();
        parameters.forEach(parameter -> names.add(parameter.path("name").asString()));
        assertThat(names).containsExactlyInAnyOrder("uuidId", "bigIntId", "bigIntIds", "page");

        var uuidId = parameter(parameters, "uuidId");
        assertThat(uuidId.path("in").asString()).isEqualTo("query");
        assertThat(uuidId.path("schema").path("type").asString()).isEqualTo("string");
        assertThat(uuidId.path("schema").path("format").asString()).isEqualTo("uuid");

        var bigIntId = parameter(parameters, "bigIntId");
        assertThat(bigIntId.path("in").asString()).isEqualTo("query");
        assertThat(bigIntId.path("schema").path("type").asString()).isEqualTo("integer");
        assertThat(bigIntId.path("schema").path("format").asString()).isEqualTo("int64");

        var bigIntIds = parameter(parameters, "bigIntIds");
        assertThat(bigIntIds.path("in").asString()).isEqualTo("query");
        assertThat(types(bigIntIds.path("schema"))).containsExactlyInAnyOrder("array", "null");
        assertThat(bigIntIds.path("schema").path("items").path("type").asString()).isEqualTo("integer");
        assertThat(bigIntIds.path("schema").path("items").path("format").asString()).isEqualTo("int64");
    }

    /**
     * swagger-core marks the types it resolves itself as nullable when the field has a {@code @Nullable} annotation. {@code TypedIdsModelConverter} does not
     * look at the annotations of the field, so a nullable typed id is documented like a non-null one. The parameter stays optional either way.
     */
    @Test
    public void nullableTypedIdFieldsAreNotDocumentedAsNullable() throws Exception
    {
        var openApiFullRaw = mockMvc.perform(get("/api-docs"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        var parameters = jsonMapper.readTree(openApiFullRaw).path("paths").path("/api/filter").path("get").path("parameters");

        assertThat(types(parameter(parameters, "page").path("schema"))).containsExactlyInAnyOrder("integer", "null");
        assertThat(types(parameter(parameters, "uuidId").path("schema"))).containsExactly("string");
        assertThat(types(parameter(parameters, "bigIntId").path("schema"))).containsExactly("integer");

        assertThat(parameter(parameters, "uuidId").path("required").asBoolean()).isFalse();
        assertThat(parameter(parameters, "bigIntId").path("required").asBoolean()).isFalse();
    }

    /**
     * The {@code type} keyword is a string or, since OpenAPI 3.1, an array of strings.
     */
    private static List<String> types(final JsonNode schema)
    {
        var type = schema.path("type");
        if (!type.isArray()) {
            return List.of(type.asString());
        }
        var types = new ArrayList<String>();
        type.forEach(item -> types.add(item.asString()));
        return types;
    }

    private static JsonNode parameter(final JsonNode parameters, final String name)
    {
        List<JsonNode> matching = new ArrayList<>();
        parameters.forEach(parameter -> {
            if (name.equals(parameter.path("name").asString())) {
                matching.add(parameter);
            }
        });
        assertThat(matching).as("parameter %s", name).hasSize(1);
        return matching.get(0);
    }

}
