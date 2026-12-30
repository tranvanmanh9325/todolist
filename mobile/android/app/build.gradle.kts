plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Debug talks to the Docker Compose stack on the host machine; 10.0.2.2 is the emulator's alias for it.
val apiUrl = providers.gradleProperty("apiUrl").getOrElse("http://10.0.2.2:5173/")
val releaseApiUrl = providers.gradleProperty("apiUrl").getOrElse("https://todo.example.com/")

// The OAuth *Web* client ID; without it the Google button is not shown.
val googleClientId = providers.gradleProperty("googleClientId")
    .orElse(providers.environmentVariable("GOOGLE_CLIENT_ID")).getOrElse("")

android {
    namespace = "io.github.tranvanmanh9325.todolist"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "io.github.tranvanmanh9325.todolist"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$googleClientId\"")
    }
    buildTypes {
        debug {
            buildConfigField("String", "API_URL", "\"$apiUrl\"")
        }
        release {
            buildConfigField("String", "API_URL", "\"$releaseApiUrl\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        warningsAsErrors = false
        abortOnError = true
    }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.material3)
    implementation(libs.backdrop)
    implementation(libs.compose.icons)
    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.compose)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.work)
    implementation(libs.retrofit)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp)
    implementation(libs.serialization.json)
    implementation(libs.coroutines.android)
    implementation(libs.credentials)
    implementation(libs.credentials.play)
    implementation(libs.googleid)
    // Play services pulls in an old Fragment that breaks the activity result API.
    implementation(libs.fragment)
    testImplementation(libs.junit)
}
