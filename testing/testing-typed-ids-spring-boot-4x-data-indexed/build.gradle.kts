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
    testImplementation(libs.testcontainers.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
