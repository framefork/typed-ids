plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    testImplementation(project(":typed-ids-jackson3"))
    testImplementation(project(":typed-ids-testing"))
    testImplementation(testFixtures(project(":typed-ids")))
    testImplementation(libs.jackson3.databind.v33)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
