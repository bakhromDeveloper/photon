import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Maxfiy sozlamalar `local.properties` da turadi (bu fayl git ga tushmaydi).
 * Kalit topilmasa bo'sh qiymat qaytadi va ilova shu kanalni yashiradi.
 */
val secrets = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun secret(key: String): String = (secrets.getProperty(key) ?: "").trim()

android {
    namespace = "app.bakhrom.photon"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "app.bakhrom.photon"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Fikr-mulohaza kanallari
        buildConfigField("String", "TELEGRAM_BOT_TOKEN", "\"${secret("telegram.botToken")}\"")
        buildConfigField("String", "TELEGRAM_CHAT_ID", "\"${secret("telegram.chatId")}\"")
        buildConfigField("String", "SUPPORT_EMAIL", "\"${secret("support.email")}\"")
    }

    /**
     * Release imzosi ham `local.properties` dan o'qiladi (git ga tushmaydi).
     * Kalit topilmasa release imzosiz yig'iladi va build to'xtamaydi.
     */
    signingConfigs {
        create("Photon Release") {
            val store = rootProject.file(
                secret("release.storeFile").ifEmpty { "keystore/photon-release.jks" }
            )
            val storePw = secret("release.storePassword")
            if (store.exists() && storePw.isNotEmpty()) {
                storeFile = store
                storePassword = storePw
                keyAlias = secret("release.keyAlias").ifEmpty { "photon" }
                keyPassword = secret("release.keyPassword").ifEmpty { storePw }
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            optimization {
                enable = false
            }
            signingConfig = signingConfigs.getByName("Photon Release").takeIf { it.storeFile != null }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}