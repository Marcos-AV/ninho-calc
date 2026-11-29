plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "br.marcos.ninhocalc"
    compileSdk = 34

    defaultConfig {
        applicationId = "br.marcos.ninhocalc"
        minSdk = 26
        targetSdk = 34
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")

        // Só processadores de celular (ARM): reduz o APK pela metade
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    // Chave fixa no repositório: permite instalar versões novas por cima da antiga
    // sem desinstalar. Uso pessoal (sideload), não é para a Play Store.
    signingConfigs {
        create("fixa") {
            storeFile = rootProject.file("keystore/ninhocalc.jks")
            storePassword = "ninhocalc"
            keyAlias = "ninhocalc"
            keyPassword = "ninhocalc"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("fixa")
        }
        debug {
            signingConfig = signingConfigs.getByName("fixa")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // OCR offline, modelo latino embutido no APK
    implementation("com.google.mlkit:text-recognition:16.0.1")
    testImplementation("junit:junit:4.13.2")
}
