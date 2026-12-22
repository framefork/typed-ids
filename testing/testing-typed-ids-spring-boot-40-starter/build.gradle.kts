plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    implementation(project(":typed-ids-spring-boot-40"))
    implementation(libs.uuidGenerator) // the app supplies the UUID generator; core keeps it compileOnly by design
    implementation(libs.hypersistence.tsid) // the app supplies the BigInt (TSID) generator; core keeps it compileOnly by design

    api(platform(libs.spring.boot.dependencies.v40))
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-json") // Boot 4 autoconfigures the tools.jackson ObjectMapper from this starter
    api("org.springframework.boot:spring-boot-starter-web") // request parameters and path variables bind to typed ids through typed-ids-spring-7

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test") // Boot 4 moved MockMvc test support into a per-slice module
    testImplementation(platform(libs.testcontainers.bom))
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.testcontainers.jdbc)
    testImplementation(libs.postgresql)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
