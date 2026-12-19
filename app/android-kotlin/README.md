# SentIA · App Android (Kotlin)

App móvil en Kotlin + Jetpack Compose ([ADR-0009](../../docs/adr/0009-app-android-kotlin.md)). Vive en `app/android-kotlin/` mientras el código Flutter siga en `app/`; al retirarlo (PR aparte) se mueve a `app/` con `git mv`.

## Requisitos
- JDK 21 (sirve el JBR de Android Studio).
- Android SDK con la plataforma **37.2** (`sdkmanager "platforms;android-37.2"`). `local.properties` con `sdk.dir` (no se versiona).

## Comandos (desde `app/android-kotlin/`)
```bash
./gradlew assembleDevDebug            # APK dev (com.sentia.app.dev)
./gradlew testDevDebugUnitTest        # tests unitarios
./gradlew lintDevDebug                # lint
./gradlew assembleDevDebug -PsentiaApiBaseUrl=http://<ip>:3000   # dispositivo físico
```
Flavors: `dev` (`.dev`, backend en `10.0.2.2:3000`), `staging` (`.staging`) y `prod`.

## Estructura
```
app/src/main/java/com/sentia/app/
  app/         raíz de navegación y tema "Serena & Calma"
  core/        config, error (Result/Failure), network, routing
  features/<x>/{data,domain,presentation}
sentia-api/    cliente GENERADO desde backend/openapi.yaml — no editar a mano
```
Dependencias `presentation → domain ← data`; `domain` sin Android ni Retrofit. Ejemplo de referencia: `features/status`.

## Cliente de la API
Tras cambiar `backend/openapi.yaml`, desde `backend/`:
```bash
npx openapi-generator-cli generate --generator-key kotlin
```
Qué se genera y qué se excluye: `sentia-api/.openapi-generator-ignore`.

## Reglas
Las de [AGENTS.md](../../AGENTS.md): la app solo habla con el backend, sin claves de proveedores en código, `BuildConfig` ni APK; textos de UI en `res/values/strings.xml`.
