plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    testImplementation(project(":typed-ids-jackson2"))
    testImplementation(project(":typed-ids-testing"))
    testImplementation(testFixtures(project(":typed-ids")))
    testImplementation(libs.jackson.databind.v2141)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
