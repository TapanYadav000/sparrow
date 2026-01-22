plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    id("com.google.dagger.hilt.android") version "2.51.1" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false
}

// Project-level build.gradle file
buildscript {
    repositories {
        google() // Ensure you have this repository
        mavenCentral()
    }
    dependencies {
        classpath ("com.google.gms:google-services:4.3.15") // Add this line with the correct version
        classpath ("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.21")
    }
}

