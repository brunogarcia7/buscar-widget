import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Carrega as credenciais de assinatura de keystore.properties (não versionado).
// Se o arquivo não existir (ex.: em um clone sem a keystore), o release cai
// para a assinatura de debug, então o projeto ainda compila.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(keystorePropertiesFile.inputStream())
    }
}
val hasReleaseKeystore = keystorePropertiesFile.exists()

android {
    namespace = "com.example.buscarwidget"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.buscarwidget"
        minSdk = 24
        targetSdk = 35
        versionCode = 10
        versionName = "2.1.0"
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            // R8: remove código/recursos não usados e ofusca para um APK menor.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Assina com a chave de release quando a keystore está disponível.
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // Física de molas (spring) para feedback de toque estilo iOS.
    implementation("androidx.dynamicanimation:dynamicanimation:1.0.0")

    // Teste de contrato dos layouts RemoteViews (evita widgets que não inflam).
    testImplementation("junit:junit:4.13.2")
}
