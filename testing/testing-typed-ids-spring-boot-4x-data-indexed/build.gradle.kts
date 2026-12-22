plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    implementation(project(":typed-ids-hibernate-72"))

    api(platform(libs.spring.boot.dependencies.v40))
    api("org.springframework.boot:spring-boot-starter-data-jpa")

    annotationProcessor(project(":typed-ids-index-java-classes-processor"))
    testAnnotationProcessor(project(":typed-ids-index-java-classes-processor"))

    testImplementation(testFixtures(project(":typed-ids-hibernate-72")))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jdbc-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Spring Boot 4.x manages org.testcontainers:testcontainers on the 2.x line, while our testcontainers-bom
    // holds the postgresql/mysql/junit-jupiter modules at 1.x — a core-vs-modules split across the
    // testcontainers 2.0 major boundary. Keep the core artifact on the same 1.x line as the modules.
    testImplementation("org.testcontainers:testcontainers") {
        version { strictly(libs.versions.testcontainers.get()) }
    }
}
