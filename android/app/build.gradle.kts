plugins {
    id("com.android.application") version "9.0.1"
}

android {
    namespace = "ru.anzhey.foodagent"
    compileSdk = 36
    sourceSets["main"].assets.srcDir("../../content")
    defaultConfig {
        applicationId = "ru.anzhey.foodagent"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
}
