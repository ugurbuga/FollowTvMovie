import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.buildConfig)
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val tmdbApiKey = (providers.environmentVariable("TMDB_API_KEY").orNull
    ?: localProperties.getProperty("TMDB_API_KEY", ""))
    .trim()
    .removeSurrounding("\"")
    .removeSurrounding("'")

buildConfig {
    packageName("com.ugurbuga.followtvmovie.core.data.config")
    buildConfigField("TMDB_API_KEY", "\"$tmdbApiKey\"")
}

kotlin {
    android {
        namespace = "com.ugurbuga.followtvmovie.core.data"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js { browser(); binaries.executable() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser(); binaries.executable() }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.engine.defaults)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.koin.core)
            implementation(libs.inspecto.ktor)
        }
    }
}
