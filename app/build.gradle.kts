plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Sürüm numarası GitHub Actions tarafından otomatik verilir (-PappVersionName=1.6 -PappVersionCode=1006).
// Elle derlerken (Android Studio) aşağıdaki varsayılanlar kullanılır.
val appVersionName: String = (project.findProperty("appVersionName") as String?) ?: "1.6"
val appVersionCode: Int = (project.findProperty("appVersionCode") as String?)?.toIntOrNull() ?: 1006

// Yayın imzası: anahtar dosyası ve şifreler ortam değişkenlerinden okunur, depoya yazılmaz.
val keystorePath: String? = System.getenv("KEYSTORE_FILE")?.takeIf { it.isNotBlank() }
val hasReleaseKey: Boolean = keystorePath != null && File(keystorePath).exists()

android {
    namespace = "com.gununmenusu.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.gununmenusu.app"
        minSdk = 26
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = File(keystorePath!!)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Yayın anahtarı yoksa derleme yine de çalışsın diye geçici debug imzası kullanılır.
            signingConfig = if (hasReleaseKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
