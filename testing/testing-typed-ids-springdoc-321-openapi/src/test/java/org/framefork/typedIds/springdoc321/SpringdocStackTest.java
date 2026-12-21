package org.framefork.typedIds.springdoc321;

import org.framefork.typedIds.swagger3.SwaggerCoreLine;
import org.framefork.typedIds.swagger3.TypedIdsModelConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The stack this module exists to test: springdoc 3.2.1 on swagger-core 3 and Spring Boot 4.1, with the auto-configuration of typed-ids-openapi-swagger3 active.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = "spring.application.name=springdoc-stack-test", // its own application context, so that the startup log is captured here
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

    @Test
    public void doesNotWarnAboutSwaggerCore(final CapturedOutput output)
    {
        assertThat(output.getOut()).contains("Started SpringdocStackTest"); // the startup log is in the captured output
        assertThat(output.getOut()).doesNotContain("needs swagger-core");
    }

}
