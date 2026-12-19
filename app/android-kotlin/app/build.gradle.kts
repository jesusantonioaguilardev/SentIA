plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// URL del backend por flavor. Se puede sobreescribir con
// `-PsentiaApiBaseUrl=http://<ip>:3000` (dispositivo físico).
// Nunca van aquí claves de proveedores de IA ni de voz: la app solo habla con
// el backend (AGENTS.md).
val apiBaseUrlOverride = providers.gradleProperty("sentiaApiBaseUrl").orNull

fun apiBaseUrl(default: String) = "\"${apiBaseUrlOverride ?: default}\""

android {
    namespace = "com.sentia.app"
    // AndroidX actual (core 1.20, Compose 1.13) exige compilar contra 37.1 o mayor.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.sentia.app"
        // TODO(etapa-0): versiones mínimas de Android pendientes (docs/12); 24 es la sugerida en docs/04.
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "SentIA Dev")
            // 10.0.2.2 es el localhost de la máquina vista desde el emulador.
            buildConfigField("String", "API_BASE_URL", apiBaseUrl("http://10.0.2.2:3000"))
        }
        create("staging") {
            dimension = "env"
            applicationIdSuffix = ".staging"
            resValue("string", "app_name", "SentIA Staging")
            // TODO(etapa-0): URL real al decidir hosting (docs/12).
            buildConfigField("String", "API_BASE_URL", apiBaseUrl("https://api.staging.sentia.invalid"))
        }
        create("prod") {
            dimension = "env"
            resValue("string", "app_name", "SentIA")
            // TODO(etapa-0): URL real al decidir hosting (docs/12).
            buildConfigField("String", "API_BASE_URL", apiBaseUrl("https://api.sentia.invalid"))
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // TODO(etapa-2): firma de release real antes de beta; nunca versionar el keystore.
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

dependencies {
    implementation(project(":sentia-api"))
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
