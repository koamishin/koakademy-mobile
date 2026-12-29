import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

val fdroidBuild = providers.gradleProperty("fdroid").map(String::toBooleanStrict).orElse(false).get()

kotlin {
    android {
       namespace = "com.example.myapplication.sharedUI"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    sourceSets {
        androidMain {
            kotlin.srcDir(if (fdroidBuild) "src/androidFoss/kotlin" else "src/androidGoogle/kotlin")
            dependencies {
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.compose.uiTooling)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.core.ktx)
                // Native Credential Manager: passkeys + Sign in with Google.
                implementation(libs.androidx.credentials)
                if (!fdroidBuild) {
                    implementation(libs.androidx.credentials.playServicesAuth)
                    implementation(libs.googleid)
                }
                // CameraX with distribution-specific offline QR/1D/2D decoder.
                implementation(libs.androidx.camera.core)
                implementation(libs.androidx.camera.camera2)
                implementation(libs.androidx.camera.lifecycle)
                implementation(libs.androidx.camera.view)
                if (fdroidBuild) implementation(libs.zxing.core)
                else implementation(libs.mlkit.barcode.scanning)
            }
        }
        if (fdroidBuild) {
            getByName("androidHostTest").kotlin.srcDir("src/androidFossHostTest/kotlin")
        }
        commonMain.dependencies {
            api(project(":sharedLogic"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(compose.materialIconsExtended)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
            implementation(libs.androidx.testExt.junit)
            implementation(libs.kotlin.test)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}