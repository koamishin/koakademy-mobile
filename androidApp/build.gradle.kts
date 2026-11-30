import java.io.File
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

val brandProps = Properties().apply {
    val customPath = project.findProperty("brandFile")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    val sourceFile = when {
        customPath == null -> file("brand.properties")
        File(customPath).isAbsolute -> File(customPath)
        else -> rootProject.file(customPath)
    }
    if (sourceFile.exists()) {
        sourceFile.inputStream().use { load(it) }
    }
}

fun brandProp(key: String, default: String): String =
    brandProps.getProperty(key)?.trim()?.ifEmpty { default } ?: default

fun quoteJavaString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    implementation(project(":sharedUI"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "com.example.myapplication"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    val brandAppId = brandProp("brand.applicationId", "com.example.myapplication")
    val brandAppName = brandProp("brand.appName", "KoAkademy")
    val brandShortCode = brandProp("brand.shortCode", "K")
    val brandLockedUrl = brandProps.getProperty("brand.lockedServerUrl")?.trim().orEmpty()
    val brandPrimaryHex = brandProp("brand.defaultPrimaryHex", "#9C4128")
    val brandSupportEmail = brandProp("brand.supportEmail", "registrar@school.edu")
    val brandSupportPhone = brandProp("brand.supportPhone", "+63285550142")

    defaultConfig {
        applicationId = brandAppId
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["brandAppName"] = brandAppName
        buildConfigField("String", "BRAND_APP_NAME", quoteJavaString(brandAppName))
        buildConfigField("String", "BRAND_SHORT_CODE", quoteJavaString(brandShortCode))
        buildConfigField("String", "BRAND_LOCKED_SERVER_URL", quoteJavaString(brandLockedUrl))
        buildConfigField("String", "BRAND_PRIMARY_HEX", quoteJavaString(brandPrimaryHex))
        buildConfigField("String", "BRAND_SUPPORT_EMAIL", quoteJavaString(brandSupportEmail))
        buildConfigField("String", "BRAND_SUPPORT_PHONE", quoteJavaString(brandSupportPhone))
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
