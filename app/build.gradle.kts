import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Intentar leer openweatherApiKey desde project properties; si no existe, leer local.properties
val localPropsFile = rootProject.file("local.properties")
val openWeatherKeyFromLocal: String? = if (localPropsFile.exists()) {
    val props = Properties()
    localPropsFile.inputStream().use { props.load(it) }
    props.getProperty("openweatherApiKey")
} else null

val openWeatherApiKeyForBuild: String = when {
    project.findProperty("openweatherApiKey") != null -> project.findProperty("openweatherApiKey").toString()
    openWeatherKeyFromLocal != null -> openWeatherKeyFromLocal
    else -> ""
}

// Intentar leer googleMapsApiKey desde project properties; si no existe, leer local.properties
val googleMapsKeyFromLocal: String? = if (localPropsFile.exists()) {
    val props = Properties()
    localPropsFile.inputStream().use { props.load(it) }
    props.getProperty("googleMapsApiKey")
} else null

val googleMapsApiKeyForBuild: String = when {
    project.findProperty("googleMapsApiKey") != null -> project.findProperty("googleMapsApiKey").toString()
    googleMapsKeyFromLocal != null -> googleMapsKeyFromLocal
    else -> ""
}

android {
    namespace = "com.example.myapplication"
    compileSdk = 36

    // Habilitar buildFeatures (buildConfig debe estar activado antes de defaultConfig para evitar validación)
    buildFeatures {
        compose = true
        // Habilitar generación de BuildConfig para permitir buildConfigField en defaultConfig
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Leer la API key desde la propiedad del proyecto 'openweatherApiKey' o desde local.properties
        buildConfigField("String", "OPENWEATHER_API_KEY", "\"$openWeatherApiKeyForBuild\"")

        // Pasar la API key de Google Maps como placeholder para el AndroidManifest
        manifestPlaceholders["com.google.android.geo.API_KEY"] = googleMapsApiKeyForBuild
    }

    buildTypes {
        release {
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
}

dependencies {

    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.1.0")

    // Network
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}