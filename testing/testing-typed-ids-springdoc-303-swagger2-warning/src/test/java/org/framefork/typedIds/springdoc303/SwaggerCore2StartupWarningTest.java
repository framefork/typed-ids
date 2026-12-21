package org.framefork.typedIds.springdoc303;

import org.framefork.typedIds.swagger3.SwaggerCoreLine;
import org.framefork.typedIds.swagger3.TypedIdsModelConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    classes = {
        Application.class,
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
class SwaggerCore2StartupWarningTest
{

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private MockMvc mockMvc;

    /**
     * One test method, because swagger-core loads {@link TypedIdsModelConverter} itself when it builds the first document,
     * and that must neither fail nor repeat the warning from the startup.
     */
    @Test
    public void startsWithOneWarningAndWithoutTheConverter(final CapturedOutput output) throws Exception
    {
        assertThat(SwaggerCoreLine.isSwaggerCore2(getClass().getClassLoader())).as("springdoc 3.0.3 brings swagger-core 2").isTrue();
        assertThat(output.getOut()).containsOnlyOnce("typed-ids-openapi-swagger3 needs swagger-core 3");
        assertThat(output.getOut().lines().filter(line -> line.contains("typed-ids-openapi-swagger3 needs swagger-core 3")))
            .singleElement().asString().contains("WARN").contains("3.2.1");
        assertThat(applicationContext.getBeansOfType(TypedIdsModelConverter.class)).isEmpty();

        var response = mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse();
        var schemas = new JsonMapper().readTree(response.getContentAsString()).path("components").path("schemas");
        assertThat(schemas.path("UserResponse").path("properties").path("title").path("type").asString()).isEqualTo("string");
        assertThat(schemas.path("UserId").path("format").asString("")).as("the typed id is not documented as a uuid").isEmpty();

        mockMvc.perform(get("/api/user").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isString());

        assertThat(output.getOut()).containsOnlyOnce("typed-ids-openapi-swagger3 needs swagger-core 3");
    }

}
