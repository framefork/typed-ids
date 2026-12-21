package org.framefork.typedIds.swagger3;

import org.jetbrains.annotations.ApiStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * On swagger-core 2.x this module does nothing, and the only visible effect would be a different OpenAPI document, so it says so in the log.
 * <p>
 * Under Spring Boot the auto-configuration logs the warning at startup; without it, the converter does when swagger-core loads it.
 * Both happen in one Spring Boot application, so the warning is logged once per JVM.
 */
@ApiStatus.Internal
public final class SwaggerCore2Warning
{

    private static final Logger LOG = LoggerFactory.getLogger(SwaggerCore2Warning.class);

    private static final AtomicBoolean LOGGED = new AtomicBoolean();

    private SwaggerCore2Warning()
    {
    }

    public static void logOnce()
    {
        if (LOGGED.compareAndSet(false, true)) {
            LOG.warn(
                "typed-ids-openapi-swagger3 needs swagger-core 3, but swagger-core 2 is on the classpath. "
                    + "The OpenAPI document does not describe typed ids as UUIDs and integers. "
                    + "Upgrade to io.swagger.core.v3:swagger-core 3.x; with springdoc-openapi, upgrade springdoc to 3.2.1 or newer."
            );
        }
    }

}
