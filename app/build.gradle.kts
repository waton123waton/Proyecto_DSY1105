import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlinx.kover")
    id("com.google.devtools.ksp")
}

// Los datos de la firma están en keystore.properties, que no se sube a GitHub.
val firma = Properties()
val archivoFirma = rootProject.file("keystore.properties")
if (archivoFirma.exists()) {
    archivoFirma.inputStream().use { firma.load(it) }
}

android {
    namespace = "com.example.proyecto_dsy1105"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.proyecto_dsy1105"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (archivoFirma.exists()) {
            create("release") {
                storeFile = rootProject.file(firma.getProperty("storeFile"))
                storePassword = firma.getProperty("storePassword")
                keyAlias = firma.getProperty("keyAlias")
                keyPassword = firma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Sin keystore.properties el APK se genera sin firmar.
            signingConfig = signingConfigs.findByName("release")
            // La optimización parcial de R8 hacía que el APK se cerrara al abrir.
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        // Las clases de Android devuelven valores por defecto en las pruebas locales.
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("io.coil-kt:coil-compose:2.7.0")

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // Base de datos local. KSP genera el código de los DAO al compilar.
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation("io.mockk:mockk:1.14.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Cobertura de la lógica (sin pantallas Compose ni el paquete data, que depende de Android): gradlew :app:koverHtmlReportDebug
kover {
    reports {
        filters {
            includes {
                packages(
                    "com.example.proyecto_dsy1105.model",
                    "com.example.proyecto_dsy1105.network",
                    "com.example.proyecto_dsy1105.repository",
                    "com.example.proyecto_dsy1105.validacion",
                    "com.example.proyecto_dsy1105.viewmodel"
                )
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
