package org.framefork.typedIds.springdoc303;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Nothing injects the auto-configuration that logs the warning, so under lazy initialization it must opt out to run at all.
 */
@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    classes = {
        Application.class,
    },
    properties = "spring.main.lazy-initialization=true",
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
class SwaggerCore2StartupWarningLazyInitializationTest
{

    @Test
    public void warnsAtStartup(final CapturedOutput output)
    {
        assertThat(output.getOut()).containsOnlyOnce("typed-ids-openapi-swagger3 needs swagger-core 3");
    }

}
