plugins {
    id("com.android.application")
}

android {
    namespace = "com.esquemario.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.esquemario.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Clave debug fija: así cada APK nuevo se instala encima sin borrar tus datos
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
