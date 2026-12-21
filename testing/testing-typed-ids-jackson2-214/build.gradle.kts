plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    testImplementation(project(":typed-ids-jackson2"))
    testImplementation(project(":typed-ids-testing"))
    testImplementation(testFixtures(project(":typed-ids")))
    testImplementation(libs.jackson.databind.v2141)
    testImplementation("com.fasterxml.jackson.core:jackson-annotations") {
        version { strictly(libs.jackson.databind.v2141.get().version!!) } // Testcontainers, through docker-java, asks for a newer one than this databind comes with
    }
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
