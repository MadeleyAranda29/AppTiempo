ElTiempo - App de ejemplo (Kotlin + Jetpack Compose)

Descripción

Esta mini-app muestra una interfaz de clima (tarjetas con temperatura, amanecer/atardecer, viento, humedad y pronóstico). Consume la API de OpenWeatherMap (Current Weather) usando Retrofit.

Requisitos

- Android Studio (recomendado) o JDK + Gradle wrapper
- Android SDK (platform-tools para adb)

Configurar API Key (obligatorio)

1) Regístrate en OpenWeatherMap (https://openweathermap.org/) y obtén tu API key.
2) Agrega la propiedad `openweatherApiKey` al archivo `local.properties` en la raíz del proyecto (E:\MyApplication2\local.properties) o en `gradle.properties`:

Ejemplo (local.properties):

openweatherApiKey=TU_API_KEY_AQUI

Nota: `local.properties` no debe incluirse en control de versiones; es buena práctica para claves locales.

Construir y ejecutar (cmd.exe)

Abrir un terminal (cmd.exe) en la raíz del proyecto y ejecutar:

```cmd
cd /d E:\MyApplication2
gradlew.bat clean assembleDebug --console=plain
```

Si la compilación termina correctamente, el APK estará en:

app\build\outputs\apk\debug\app-debug.apk

Instalar el APK en el emulador o dispositivo:

```cmd
adb devices
adb install -r --user 0 "app\build\outputs\apk\debug\app-debug.apk"
```

Si obtienes INSTALL_FAILED_USER_RESTRICTED, revisa la sección "Problemas con el emulador" abajo.

Usar desde Android Studio

- File > Sync Project with Gradle Files
- Ejecutar la app con Run 'app' (selecciona un AVD o dispositivo conectado)

Problemas comunes y soluciones

- Si Android Studio sigue marcando errores de referencias a `libs`/`alias` o errores de sincronización: File > Sync Project with Gradle Files y luego File > Invalidate Caches / Restart.

- Si obtienes errores relacionados con la versión de `kotlinCompilerExtensionVersion`, añade dentro de `android {}` en `app/build.gradle.kts`:

```kotlin
composeOptions {
  kotlinCompilerExtensionVersion = "<version-compatibla>"
}
```

La versión exacta la suele indicar el mensaje de error. Si no, dime el error y te ayudo a elegir la versión correcta.

Problemas con el emulador (INSTALL_FAILED_USER_RESTRICTED)

- Emuladores con Google Play pueden bloquear instalaciones por ADB por políticas.
- Soluciones:
  - En el emulador: Settings -> System -> About phone -> toca 7 veces Build number -> Developer options -> activar USB debugging y "Install via USB" si aparece.
  - Usar un AVD sin Google Play (en AVD Manager, seleccionar una System Image sin la columna "Play").
  - Wipe Data del AVD o crear uno nuevo.

Qué archivos implementé (resumen)

- `MainActivity.kt` - Activity que carga el Composable principal.
- `MainScreen.kt` - UI con composables para mostrar clima, loading, error y pronóstico.
- `ui/theme/*` - colores, typografías y tema Material3.
- `data/network` - `RetrofitClient`, `WeatherService` y modelos (`WeatherResponse.kt`).
- `data/WeatherRepository.kt` - repositorio que usa Retrofit.
- `ui/weather/WeatherViewModel.kt` - ViewModel con `StateFlow` (Loading/Success/Error).
- `app/build.gradle.kts` - dependencias: Retrofit, Gson, OkHttp, Coroutines, Material icons, Compose.
- `AndroidManifest.xml` - permiso INTERNET añadido.

Personalizar coordenadas

En `MainScreen.kt` por defecto uso coordenadas de Madrid (lat=40.4168, lon=-3.7038). Puedes cambiarlas directamente en ese archivo o exponer UI para que el usuario ponga coordenadas.

Siguientes pasos que puedo hacer por ti

- Si quieres, añado manejo del pronóstico (5-day forecast) usando la API de OpenWeatherMap (endpoints distintos).
- Crear pruebas unitarias mínimas o UI tests.
- Mejorar el diseño (animaciones, imágenes de fondo según condición climática) o localización.

Si quieres que intente compilar o ejecutar algo desde aquí, pega la salida de `gradlew.bat assembleDebug` o la salida de `adb install` si falla la instalación; te ayudo a interpretarla y corregirla.
