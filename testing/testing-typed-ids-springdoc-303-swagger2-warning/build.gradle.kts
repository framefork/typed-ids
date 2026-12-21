plugins {
    id("org.framefork.build.library-internal")
}

// typed-ids-openapi-swagger3 in an application it does not support: springdoc 3.0.3 uses swagger-core 2, so the module must warn and do nothing else.
dependencies {
    implementation(project(":typed-ids"))
    implementation(project(":typed-ids-jackson3"))
    implementation(project(":typed-ids-openapi-swagger3"))

    api(platform(libs.spring.boot.dependencies.v40))
    api("org.springframework.boot:spring-boot-starter-web")
    api("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3")

    annotationProcessor(project(":typed-ids-index-java-classes-processor"))
    testAnnotationProcessor(project(":typed-ids-index-java-classes-processor"))

    testImplementation(project(":typed-ids-testing"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test") // Boot 4 moved MockMvc test support into a per-slice module
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    forkEvery = 1 // the warning is logged once per JVM, and every test class here expects to see it
}
