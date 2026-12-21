package org.framefork.typedIds.springdoc321;

import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntity;
import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntityId;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntity;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntityId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = {
        "framefork.typed-ids.openapi.as-ref=true",
        "springdoc.api-docs.path=/api-docs",
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
class OpenApiSchemaIdsAsRefsTest
{

    private final JsonMapper jsonMapper = new JsonMapper();

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void verifySchema() throws Exception
    {
        var openApiFullRaw = mockMvc.perform(get("/api-docs"))
            .andReturn()
            .getResponse()
            .getContentAsString();
        assertThat(openApiFullRaw).as("OpenAPI document body").isNotBlank();

        var schemas = jsonMapper.readTree(openApiFullRaw).path("components").path("schemas");
        var uuidEntityId = schemas.path(UuidAppGeneratedExplicitMappingEntity.class.getSimpleName()).path("properties").path("id");
        var bigIntEntityId = schemas.path(BigIntAppGeneratedExplicitMappingEntity.class.getSimpleName()).path("properties").path("id");

        assertThat(uuidEntityId.path("$ref").asString()).isEqualTo("#/components/schemas/" + UuidAppGeneratedExplicitMappingEntityId.class.getSimpleName());
        assertThat(bigIntEntityId.path("$ref").asString()).isEqualTo("#/components/schemas/" + BigIntAppGeneratedExplicitMappingEntityId.class.getSimpleName());

        var uuidId = schemas.path(UuidAppGeneratedExplicitMappingEntityId.class.getSimpleName());
        assertThat(uuidId.path("type").asString()).isEqualTo("string");
        assertThat(uuidId.path("format").asString()).isEqualTo("uuid");

        var bigIntId = schemas.path(BigIntAppGeneratedExplicitMappingEntityId.class.getSimpleName());
        assertThat(bigIntId.path("type").asString()).isEqualTo("integer");
        assertThat(bigIntId.path("format").asString()).isEqualTo("int64");
    }

}
