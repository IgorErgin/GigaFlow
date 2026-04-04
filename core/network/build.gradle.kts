plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.github.igorergin.gigaflow.core.network"
    compileSdk = 36

    defaultConfig {

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(libs.bundles.network)
    implementation(libs.hilt.android)
    implementation("androidx.compose.runtime:runtime:1.7.0")
    ksp(libs.hilt.compiler)
    testImplementation(libs.junit)
}