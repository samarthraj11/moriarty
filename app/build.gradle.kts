import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

// Backend config lives in local.properties (never committed): GOOGLE_WEB_CLIENT_ID, SUPABASE_URL, SUPABASE_ANON_KEY
val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.moriartystudio.moriarty"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.moriartystudio.moriarty"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.1.1"
        for (key in listOf("GOOGLE_WEB_CLIENT_ID", "SUPABASE_URL", "SUPABASE_ANON_KEY")) {
            buildConfigField("String", key, "\"${localProperties.getProperty(key, "")}\"")
        }
    }

    buildTypes {
        release {
            // Strips unused code and resources, which is mostly the icon library.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    // Set by scripts/release.sh. Without them the release bundle is left unsigned.
    val keystore = System.getenv("MORIARTY_KEYSTORE")
    val keystorePassword = System.getenv("MORIARTY_KEYSTORE_PASSWORD")
    if (keystore != null && keystorePassword != null) {
        val upload = signingConfigs.create("upload") {
            storeFile = file(keystore)
            storePassword = keystorePassword
            keyAlias = System.getenv("MORIARTY_KEY_ALIAS") ?: "upload"
            keyPassword = keystorePassword
        }
        buildTypes.getByName("release").signingConfig = upload
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.orbit.compose)
    implementation(libs.orbit.viewmodel)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.google.googleid)

    testImplementation(libs.junit)
    testImplementation(libs.json)

    debugImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
