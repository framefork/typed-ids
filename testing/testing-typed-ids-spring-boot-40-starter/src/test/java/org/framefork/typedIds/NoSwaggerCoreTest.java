package org.framefork.typedIds;

import org.framefork.typedIds.swagger3.SwaggerCoreLine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The starter brings typed-ids-openapi-swagger3 to every application, so one without swagger-core must not get the warning about swagger-core 2.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = "spring.application.name=no-swagger-core-test", // its own application context, so that the startup log is captured here
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class NoSwaggerCoreTest
{

    @Test
    public void startsWithoutWarningAboutSwaggerCore(final CapturedOutput output)
    {
        assertThat(SwaggerCoreLine.isSwaggerCore2(getClass().getClassLoader())).isFalse();
        assertThat(SwaggerCoreLine.isSwaggerCore3(getClass().getClassLoader())).isFalse();

        assertThat(output.getOut()).contains("Started NoSwaggerCoreTest"); // the startup log is in the captured output
        assertThat(output.getOut()).doesNotContain("needs swagger-core");
    }

}
