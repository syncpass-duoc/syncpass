import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val registroBaseUrl = localProperties.getProperty("registroBaseUrl", "http://10.0.2.2:8080/")
val actividadesBaseUrl = localProperties.getProperty("actividadesBaseUrl", "http://10.0.2.2:8081/")
require(registroBaseUrl.startsWith("http://") || registroBaseUrl.startsWith("https://")) {
    "registroBaseUrl debe comenzar con http:// o https://"
}
require(registroBaseUrl.endsWith("/")) {
    "registroBaseUrl debe terminar con /"
}
require(actividadesBaseUrl.startsWith("http://") || actividadesBaseUrl.startsWith("https://")) {
    "actividadesBaseUrl debe comenzar con http:// o https://"
}
require(actividadesBaseUrl.endsWith("/")) {
    "actividadesBaseUrl debe terminar con /"
}

android {
    namespace = "com.example.syncpass"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.syncpass"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        resValue("string", "registro_base_url", registroBaseUrl)
        resValue("string", "actividades_base_url", actividadesBaseUrl)
    }

    buildTypes {
        release {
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
        resValues = true
    }
}

dependencies {

    // dependencias del scaffold y navController
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.10.2")

    // Base de datos room
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")

    // Conexion con el server
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // sincronizacion en segundo plano
    implementation("androidx.work:work-runtime:2.12.0")

    // Cámara y lectura de códigos QR
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Mapa
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    implementation("com.google.android.gms:play-services-location:21.3.0")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
