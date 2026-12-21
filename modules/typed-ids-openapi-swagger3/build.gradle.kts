plugins {
    id("org.framefork.build.library-published")
    id("org.framefork.build.auto-service")
}

dependencies {
    api(project(":typed-ids"))

    // compileOnly: the application's springdoc, or its own declaration, brings swagger-core. An application on swagger-core 2 gets a warning (SwaggerCore2Warning);
    // a transitive swagger-core 3 from here would put a second jar with the same classes on its classpath instead.
    compileOnly(libs.swagger.v3.core)

    implementation(libs.slf4j.api) // the warning about swagger-core 2 must also reach applications without Spring

    // The Boot auto-config (@AutoConfiguration + @ConfigurationProperties) compiles against these,
    // but stays dormant for non-Boot consumers: the imports file is only read by Boot and the conditions gate the bean.
    compileOnly(libs.spring.boot.v401)
    compileOnly(libs.spring.boot.autoconfigure.v401)
    annotationProcessor(libs.spring.boot.configuration.processor)

    // Only SpringDocUtils, to register typed ids as simple types for @ParameterObject; the registration is skipped without SpringDoc on the classpath.
    // Not transitive: SpringDoc's own swagger-core and Spring Boot dependencies must not reach this module's compile classpath.
    compileOnly(libs.springdoc.openapi.starter.common.v321) {
        isTransitive = false
    }

    compileOnly(libs.jetbrains.annotations)

    testImplementation(project(":typed-ids-testing"))
    testImplementation(libs.swagger.v3.core)
    testImplementation(libs.spring.boot.v401)
    testImplementation(libs.spring.boot.autoconfigure.v401)
    testImplementation(libs.spring.boot.test.v401)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

project.description = "TypeIds seamless integration with swagger-core 3.x (Jackson 3), and any systems that use it"
