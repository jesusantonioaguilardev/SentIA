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
  shared/components/  componentes del sistema de diseño + ComponentCatalog (previews)
  features/<x>/{data,domain,presentation}
sentia-api/    cliente GENERADO desde backend/openapi.yaml — no editar a mano
```
Dependencias `presentation → domain ← data`; `domain` sin Android ni Retrofit. Ejemplo de referencia: `features/status`.

## Sistema de diseño
Tokens en `app/theme/` (`Tokens.kt`: espaciado, rellenos, radios, formas, bordes, elevación, tamaños; `Color.kt` y `SentiaColors.kt`; `Type.kt`). Las pantallas usan los componentes de `shared/components/` y nunca escriben colores, tamaños ni fuentes a mano. Rojo (`colorScheme.error`) solo para crisis y errores. El modo oscuro es derivado y está **por validar** (ADR-0008); `ThemeContrastTest` comprueba contraste AA en ambos temas. Para revisar los componentes, abre las previews de `ComponentCatalog.kt` en Android Studio.

## Responsive
`shared/layout/`: `currentWindowSize` da la clase de ancho y alto (Compact < 600 dp, Medium < 840 dp, Expanded; límites en `Breakpoints`), el margen, la separación y las columnas de tarjetas. `ProvideWindowSize` va una vez en la raíz (y en las previews). Para pantallas: `ConstrainedContent` (columna centrada con ancho máximo legible), `ResponsiveGrid`, `ListDetailLayout` y `ResponsiveLayout`. Nada de alturas fijas: el contenido crece con el texto del sistema. El catálogo tiene previews en los tamaños de docs/04, plegable y texto ×2.

## Cliente de la API
Tras cambiar `backend/openapi.yaml`, desde `backend/`:
```bash
npm run contract        # exporta openapi.yaml y regenera los clientes Dart y Kotlin
npm run client:kotlin   # solo el cliente Kotlin
```
Qué se genera y qué se excluye: `sentia-api/.openapi-generator-ignore`.

## Reglas
Las de [AGENTS.md](../../AGENTS.md): la app solo habla con el backend, sin claves de proveedores en código, `BuildConfig` ni APK; textos de UI en `res/values/strings.xml`.
