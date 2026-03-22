// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    id("com.google.devtools.ksp") version "2.3.4"
    id("com.google.dagger.hilt.android") version "2.59.2" apply false
    kotlin("jvm") version "2.3.0"
    kotlin("plugin.serialization") version "2.3.0"
}