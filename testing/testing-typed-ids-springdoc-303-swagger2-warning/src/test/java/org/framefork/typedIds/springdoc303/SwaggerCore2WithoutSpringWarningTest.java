package org.framefork.typedIds.springdoc303;

import io.swagger.v3.core.converter.ModelConverters;
import org.framefork.typedIds.swagger3.TypedIdsModelConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Without an application context, the warning comes from the converter that swagger-core loads through {@link java.util.ServiceLoader}.
 */
@ExtendWith(OutputCaptureExtension.class)
class SwaggerCore2WithoutSpringWarningTest
{

    @Test
    public void warnsWhenSwaggerCoreLoadsTheConverter(final CapturedOutput output)
    {
        var modelConverters = ModelConverters.getInstance();
        assertThat(modelConverters.getConverters()).hasAtLeastOneElementOfType(TypedIdsModelConverter.class);
        assertThat(modelConverters.readAll(DummyController.UserResponse.class)).containsKey("UserResponse");

        assertThat(output.getOut()).containsOnlyOnce("typed-ids-openapi-swagger3 needs swagger-core 3");
    }

}
