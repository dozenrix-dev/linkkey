plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.linkkey.keyboard"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.linkkey.keyboard"
        minSdk = 23; targetSdk = 34; versionCode = 1; versionName = "1.0"
        ndk { abiFilters += listOf("arm64-v8a") }   // modern phones only = smaller APK
    }
    buildTypes {
        release {
            isMinifyEnabled = true; isShrinkResources = true       // compress the app
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")      // installs directly, no store needed
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation("com.google.mlkit:translate:17.0.3") }   // language packs download on demand, not bundled
