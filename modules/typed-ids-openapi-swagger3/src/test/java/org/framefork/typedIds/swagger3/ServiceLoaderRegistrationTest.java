package org.framefork.typedIds.swagger3;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import org.framefork.typedIds.swagger3.uuid.UuidAppGeneratedExplicitMappingEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Without Spring, swagger-core registers the converter itself: it finds it through {@link java.util.ServiceLoader}.
 */
@SuppressWarnings("rawtypes")
final class ServiceLoaderRegistrationTest
{

    @Test
    void swaggerCoreFindsTheConverterAndDocumentsTypedIds()
    {
        ModelConverters.reset(); // other tests in this JVM add and remove converters of the shared instance

        var modelConverters = ModelConverters.getInstance();
        assertThat(modelConverters.getConverters()).hasAtLeastOneElementOfType(TypedIdsModelConverter.class);

        var schemas = modelConverters.readAll(UuidAppGeneratedExplicitMappingEntity.class);
        Schema idSchema = schemas.get(UuidAppGeneratedExplicitMappingEntity.class.getSimpleName() + "_Id");
        assertThat(idSchema).isNotNull();
        assertThat(idSchema.getType()).isEqualTo("string");
        assertThat(idSchema.getFormat()).isEqualTo("uuid");
    }

}
