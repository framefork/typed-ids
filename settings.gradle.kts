pluginManagement {
    repositories {
        maven {
            name = "framefork"
            url = uri("https://maven.framefork.org")
            content { includeGroupAndSubgroups("org.framefork.build") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.framefork.build") version "0.12.0"
}

framefork {
    minJavaVersion = 17
    jdkVersion = 25
    jspecifyMode = true
    dependencyLocking = true
}

rootProject.name = "typed-ids"
