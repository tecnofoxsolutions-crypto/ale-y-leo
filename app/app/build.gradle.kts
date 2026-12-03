import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) // genera el código de Room
}

// URL del backend. Por defecto http://10.0.2.2:8080/ (así ve el emulador al PC).
// Para un teléfono real, agrega en local.properties la IP del PC en la red local, por ejemplo:
//   urlApi=http://192.168.1.5:8080/
// local.properties no se sube al repositorio: cada integrante pone su propia IP.
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val urlApi: String = propiedadesLocales.getProperty("urlApi") ?: "http://10.0.2.2:8080/"

// La app solo permite http hacia los servidores de res/xml/network_security_config.xml.
// Si urlApi apunta a otra IP, la app no podría conectarse: mejor que la compilación avise.
val hostApi: String = URI(urlApi).host
check(file("src/main/res/xml/network_security_config.xml").readText().contains(">$hostApi<")) {
    "La IP $hostApi de urlApi no está en res/xml/network_security_config.xml: agrégala como <domain>."
}

// Firma del APK release (AP-25). Las claves están en keystore.properties, junto al keystore,
// y ninguno de los dos se sube al repositorio. Si el archivo no existe, el release queda sin firmar.
val archivoFirma = rootProject.file("keystore.properties")
val firma = Properties().apply {
    if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
}

android {
    namespace = "com.aleyleo.app"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.aleyleo.app"
        minSdk = 26 // Android 8.0: permite probar en casi cualquier teléfono
        targetSdk = 36
        versionCode = 2
        versionName = "1.0" // entrega final: conectada al backend

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // La URL del backend queda en un solo lugar: en el código se lee como BuildConfig.URL_BASE.
        buildConfigField("String", "URL_BASE", "\"$urlApi\"")
    }

    signingConfigs {
        create("release") {
            if (archivoFirma.exists()) {
                storeFile = rootProject.file(firma.getProperty("storeFile"))
                storePassword = firma.getProperty("storePassword")
                keyAlias = firma.getProperty("keyAlias")
                keyPassword = firma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (archivoFirma.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true // genera la clase BuildConfig (para URL_BASE)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Ciclo de vida y ViewModel
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Jetpack Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Navegación entre pantallas
    implementation(libs.androidx.navigation.compose)

    // Base de datos local
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Lector de QR
    implementation(libs.google.code.scanner)

    // Conexión con el backend: Retrofit arma las llamadas, Gson convierte JSON y OkHttp las envía
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Token de la sesión guardado en el teléfono
    implementation(libs.androidx.datastore.preferences)

    // Fotos del catálogo desde el servidor
    implementation(libs.coil.compose)

    // GPS: ubicación actual para llenar la dirección (AP-22)
    implementation(libs.play.services.location)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
