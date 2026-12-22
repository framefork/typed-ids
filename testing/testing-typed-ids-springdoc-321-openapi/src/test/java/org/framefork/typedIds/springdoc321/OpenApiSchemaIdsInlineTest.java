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
        "framefork.typed-ids.openapi.as-ref=false",
        "springdoc.api-docs.path=/api-docs",
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
class OpenApiSchemaIdsInlineTest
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

        assertThat(schemas.path(UuidAppGeneratedExplicitMappingEntityId.class.getSimpleName()).isMissingNode()).isTrue();
        assertThat(schemas.path(BigIntAppGeneratedExplicitMappingEntityId.class.getSimpleName()).isMissingNode()).isTrue();

        assertThat(uuidEntityId.path("type").asString()).isEqualTo("string");
        assertThat(uuidEntityId.path("format").asString()).isEqualTo("uuid");
        assertThat(bigIntEntityId.path("type").asString()).isEqualTo("integer");
        assertThat(bigIntEntityId.path("format").asString()).isEqualTo("int64");
    }

}
