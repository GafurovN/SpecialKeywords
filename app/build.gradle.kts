plugins {
    id("com.android.application") version "9.5.3"
}

android {
    namespace = "com.example.specialkeywords"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.specialkeywords"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}
