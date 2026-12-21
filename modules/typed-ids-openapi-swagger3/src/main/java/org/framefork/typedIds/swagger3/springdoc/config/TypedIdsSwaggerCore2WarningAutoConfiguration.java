package org.framefork.typedIds.swagger3.springdoc.config;

import org.framefork.typedIds.swagger3.SwaggerCore2Warning;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Lazy;

/**
 * Logs a warning at startup when the application has swagger-core 2.x, where {@link TypedIdsOpenApiAutoConfiguration} stays off.
 */
@AutoConfiguration
@Conditional(OnSwaggerCore2Condition.class)
@Lazy(false) // nothing injects this bean, so under spring.main.lazy-initialization it would never be created and never warn
public class TypedIdsSwaggerCore2WarningAutoConfiguration
{

    public TypedIdsSwaggerCore2WarningAutoConfiguration()
    {
        SwaggerCore2Warning.logOnce();
    }

}
