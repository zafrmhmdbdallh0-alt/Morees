plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.murshid.morseflash"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.murshid.morseflash"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies { implementation("androidx.webkit:webkit:1.11.0") }
