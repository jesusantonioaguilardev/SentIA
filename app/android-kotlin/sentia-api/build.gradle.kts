// Cliente de la API de SentIA generado desde backend/openapi.yaml (generador
// "kotlin" en backend/openapitools.json). No editar src/ a mano: regenerar con
// `npx openapi-generator-cli generate --generator-key kotlin` desde backend/.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

// Mismo bytecode que :app (Java 17) sin exigir un JDK 17 instalado.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    api(libs.retrofit)
    api(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
}
