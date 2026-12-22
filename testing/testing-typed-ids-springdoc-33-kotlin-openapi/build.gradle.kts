import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

plugins {
    id("org.framefork.build.library-internal")
}

// typed-ids-openapi-swagger3 in a Kotlin application: springdoc reads the nullability of a property from its Kotlin type.
dependencies {
    testImplementation(project(":typed-ids"))
    testImplementation(project(":typed-ids-jackson3"))
    testImplementation(project(":typed-ids-openapi-swagger3"))

    testImplementation(platform(libs.spring.boot.dependencies.v42))
    testImplementation("org.springframework.boot:spring-boot-starter-web")
    testImplementation("org.springdoc:springdoc-openapi-starter-webmvc-api:3.3.0")
    testImplementation("tools.jackson.module:jackson-module-kotlin")
    testImplementation("org.jetbrains.kotlin:kotlin-reflect")

    testImplementation(project(":typed-ids-testing"))
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test") // Boot 4 moved MockMvc test support into a per-slice module
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Spring Boot 4.2 manages a newer Kotlin than the compiler of this build can read, so only the runtime uses that one.
val kotlinCompilerVersion = extensions.getByType<KotlinJvmProjectExtension>().coreLibrariesVersion
configurations.named("testCompileClasspath") {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(kotlinCompilerVersion)
        }
    }
}
