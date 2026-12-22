package org.framefork.typedIds.springdoc321;

import org.framefork.typedIds.swagger3.SwaggerCoreLine;
import org.framefork.typedIds.swagger3.TypedIdsModelConverter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The stack this module exists to test: springdoc 3.2.1 on swagger-core 3 and Spring Boot 4.1, with the auto-configuration of typed-ids-openapi-swagger3 active.
 */
@SpringBootTest(
    classes = {
        Application.class,
    },
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
class SpringdocStackTest
{

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    public void swagger3ConverterIsRegisteredOnTheExpectedStack()
    {
        assertThat(SpringBootVersion.getVersion()).startsWith("4.1.");
        assertThat(SwaggerCoreLine.isSwaggerCore3(getClass().getClassLoader())).isTrue();
        assertThat(applicationContext.getBeansOfType(TypedIdsModelConverter.class)).hasSize(1);
    }

}
