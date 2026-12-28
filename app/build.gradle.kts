plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.noted.app"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.noted.app"
        minSdk = 24
        targetSdk = 36
        versionCode = (System.getenv("APP_VERSION_CODE") ?: "1").toInt()
        versionName = System.getenv("APP_VERSION_NAME") ?: "1.0"
    }

    // Sideload key: this keystore is committed on purpose so every build (local and
    // CI) produces APKs signed with the SAME key, which lets users install updates
    // over an existing install. It is a public, non-secret key: anyone can sign an
    // APK with it. Switch to GitHub-repo secrets before publishing on Play.
    signingConfigs {
        create("sideload") {
            storeFile = file("${rootProject.projectDir}/keystore/noted-debug.keystore")
            storePassword = System.getenv("APP_STORE_PASSWORD") ?: "noteddebug"
            keyAlias = System.getenv("APP_KEY_ALIAS") ?: "noteddebugkey"
            keyPassword = System.getenv("APP_KEY_PASSWORD") ?: "noteddebug"
        }
        getByName("debug") {
            storeFile = signingConfigs.getByName("sideload").storeFile
            storePassword = signingConfigs.getByName("sideload").storePassword
            keyAlias = signingConfigs.getByName("sideload").keyAlias
            keyPassword = signingConfigs.getByName("sideload").keyPassword
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            // R8 code shrinking + resource shrinking: the release APK drops from
            // ~14 MB to roughly half that, which also makes installs faster.
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("sideload")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.maxHeapSize = "1024m"
            it.systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.01.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.activity:activity-compose:1.12.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")

    implementation("androidx.navigation:navigation-compose:2.9.7")
    // Frame timing for the smoothness log (debug builds only at runtime).
    implementation("androidx.metrics:metrics-performance:1.0.0")

    implementation("androidx.core:core-ktx:1.15.0")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    implementation("androidx.datastore:datastore-preferences:1.2.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Kotlin compiler settings (replaces the deprecated kotlinOptions block).
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}
