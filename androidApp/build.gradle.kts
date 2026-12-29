import java.io.File
import java.net.URI
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

buildscript {
    if (!providers.gradleProperty("fdroid").map(String::toBooleanStrict).orElse(false).get()) {
        repositories { google(); mavenCentral() }
        dependencies { classpath("com.google.gms:google-services:4.4.2") }
    }
}

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

val fdroidBuild = providers.gradleProperty("fdroid").map(String::toBooleanStrict).orElse(false).get()

val brandProps = Properties().apply {
    val customPath = project.findProperty("brandFile")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    val sourceFile = when {
        customPath == null -> file("brand.properties")
        File(customPath).isAbsolute -> File(customPath)
        else -> rootProject.file(customPath)
    }
    if (sourceFile.exists()) {
        val normalized = sourceFile.readText(Charsets.UTF_8).removePrefix("\uFEFF")
        normalized.reader().use { load(it) }
    }
}

fun brandProp(key: String, default: String): String =
    brandProps.getProperty(key)?.trim()?.ifEmpty { default } ?: default

fun brandPathProp(key: String, gradlePropName: String): File? {
    val raw = project.findProperty(gradlePropName)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        ?: brandProps.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    val customBrandFile = project.findProperty("brandFile")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    val baseDir = if (customBrandFile != null) {
        val bf = if (File(customBrandFile).isAbsolute) File(customBrandFile) else rootProject.file(customBrandFile)
        bf.parentFile ?: rootProject.projectDir
    } else {
        projectDir
    }
    val direct = File(raw)
    return if (direct.isAbsolute) direct else File(baseDir, raw)
}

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
    if (!fdroidBuild) implementation(libs.firebase.messaging)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlin.testJunit)

    androidTestImplementation(libs.androidx.testRunner)
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.junit)
}

android {
    namespace = "com.example.myapplication"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    val brandAppId = brandProp("brand.applicationId", "com.koamishin.koakademy")
    val brandAppName = brandProp("brand.appName", "KoAkademy")
    val brandShortCode = brandProp("brand.shortCode", "K")
    val brandLockedUrl = brandProps.getProperty("brand.lockedServerUrl")?.trim().orEmpty()
    val brandPrimaryHex = brandProp("brand.defaultPrimaryHex", "#3B5BDB")
    val brandSupportEmail = brandProp("brand.supportEmail", "registrar@school.edu")
    val brandSupportPhone = brandProp("brand.supportPhone", "+63285550142")
    val brandUpdateRepo = brandProp("brand.updateRepo", "koamishin/koakademy-mobile")
    val brandFirebaseAppId = brandProp("brand.firebaseAppId", "")
    val brandFirebaseApiKey = brandProp("brand.firebaseApiKey", "")
    val brandFirebaseProjectId = brandProp("brand.firebaseProjectId", "")
    val brandFirebaseSenderId = brandProp("brand.firebaseSenderId", "")
    val brandGoogleServicesFile = brandPathProp("brand.googleServicesJson", "brandGoogleServicesJson")
        ?.takeIf { it.exists() }
    val defaultGoogleServicesFile = file("google-services.json")
    if (!fdroidBuild && brandGoogleServicesFile != null && brandGoogleServicesFile.canonicalPath != defaultGoogleServicesFile.canonicalPath) {
        brandGoogleServicesFile.copyTo(defaultGoogleServicesFile, overwrite = true)
    }
    val brandVersionCode = (project.findProperty("brandVersionCode")?.toString()?.trim()?.toIntOrNull())
        ?: brandProp("brand.versionCode", "533").toIntOrNull()
        ?: 533
    val brandVersionName = project.findProperty("brandVersionName")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        ?: brandProp("brand.versionName", "0.5.33")
    val derivedHost = brandLockedUrl.takeIf { it.isNotBlank() }?.let { rawUrl ->
        runCatching { URI(rawUrl).host?.takeIf { it.isNotBlank() } }.getOrNull()
    }
    val brandAppLinkHost = brandProp("brand.appLinkHost", derivedHost ?: "portal.koakademy.invalid")

    brandPathProp("brand.resOverlayDir", "brandResDir")?.takeIf { it.exists() }?.let { overlayDir ->
        listOf("debug", "release").forEach { buildType ->
            sourceSets.getByName(buildType).res.directories.add(overlayDir.absolutePath)
        }
    }

    val keystoreFile = (project.findProperty("keystoreFile")?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv("ANDROID_KEYSTORE_PATH")?.trim()?.takeIf { it.isNotEmpty() })
        ?.let { path -> if (File(path).isAbsolute) File(path) else rootProject.file(path) }
        ?.takeIf { it.exists() }

    if (keystoreFile != null) {
        signingConfigs {
            create("release") {
                storeFile = keystoreFile
                storePassword = project.findProperty("keystorePassword")?.toString()
                    ?: System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = project.findProperty("keyAlias")?.toString()
                    ?: System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = project.findProperty("keyPassword")?.toString()
                    ?: System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    defaultConfig {
        applicationId = brandAppId
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = brandVersionCode
        versionName = brandVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        manifestPlaceholders["brandAppName"] = brandAppName
        manifestPlaceholders["brandAppLinkHost"] = brandAppLinkHost
        val assetStatementsJson = if (!brandAppLinkHost.endsWith(".invalid")) {
            "[{\\\"include\\\": \\\"https://$brandAppLinkHost/.well-known/assetlinks.json\\\"}]"
        } else {
            "[]"
        }
        resValue("string", "asset_statements", assetStatementsJson)
        buildConfigField("String", "BRAND_APP_NAME", quoteJavaString(brandAppName))
        buildConfigField("String", "BRAND_SHORT_CODE", quoteJavaString(brandShortCode))
        buildConfigField("String", "BRAND_LOCKED_SERVER_URL", quoteJavaString(brandLockedUrl))
        buildConfigField("String", "BRAND_PRIMARY_HEX", quoteJavaString(brandPrimaryHex))
        buildConfigField("String", "BRAND_SUPPORT_EMAIL", quoteJavaString(brandSupportEmail))
        buildConfigField("String", "BRAND_SUPPORT_PHONE", quoteJavaString(brandSupportPhone))
        buildConfigField("String", "BRAND_UPDATE_REPO", quoteJavaString(brandUpdateRepo))
        buildConfigField("String", "BRAND_FIREBASE_APP_ID", quoteJavaString(if (fdroidBuild) "" else brandFirebaseAppId))
        buildConfigField("String", "BRAND_FIREBASE_API_KEY", quoteJavaString(if (fdroidBuild) "" else brandFirebaseApiKey))
        buildConfigField("String", "BRAND_FIREBASE_PROJECT_ID", quoteJavaString(if (fdroidBuild) "" else brandFirebaseProjectId))
        buildConfigField("String", "BRAND_FIREBASE_SENDER_ID", quoteJavaString(if (fdroidBuild) "" else brandFirebaseSenderId))
    }
    flavorDimensions += "distribution"
    productFlavors {
        if (fdroidBuild) {
            create("fdroid") {
                dimension = "distribution"
                buildConfigField("boolean", "ENABLE_IN_APP_SELF_UPDATE", "false")
            }
        } else {
            create("direct") {
                dimension = "distribution"
                buildConfigField("boolean", "ENABLE_IN_APP_SELF_UPDATE", "true")
            }
            create("play") {
                dimension = "distribution"
                buildConfigField("boolean", "ENABLE_IN_APP_SELF_UPDATE", "false")
            }
        }
    }
    if (!fdroidBuild) {
        listOf("direct", "play").forEach { flavor ->
            sourceSets.getByName(flavor).kotlin.directories.add("src/google/kotlin")
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            if (keystoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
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
        resValues = true
    }
}

if (!fdroidBuild && file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
