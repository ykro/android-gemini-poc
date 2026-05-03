# Android Gemini POC

Proof of concept de una app Android nativa (Kotlin + Jetpack Compose) que invoca la **Gemini API** a través del SDK [**Firebase AI Logic**](https://firebase.google.com/docs/ai-logic). El usuario escribe un prompt, presiona un botón, y la app muestra la respuesta del modelo `gemini-2.5-flash`.

## ¿Qué hace?

Una sola pantalla con:
- Un campo de texto para tu prompt.
- Un botón **Enviar a Gemini**.
- El resultado (texto) del modelo, o un spinner mientras carga, o un mensaje de error.

La llamada al modelo se hace desde un `ViewModel` y se ejecuta sobre `viewModelScope`, devolviendo el resultado a la UI vía un `sealed interface UiState`.

## Stack

| Capa | Versión |
|---|---|
| Kotlin | 2.3.20 |
| Jetpack Compose | BoM 2026.03.01 |
| Android Gradle Plugin | 9.0.1 |
| `compileSdk` / `targetSdk` | 36 |
| `minSdk` | 24 |
| Firebase BoM | 34.12.0 |
| `firebase-ai` (Firebase AI Logic) | resuelta por la BoM |
| Modelo | `gemini-3.1-flash-lite-preview` |
| Backend | `GenerativeBackend.googleAI()` (Gemini Developer API) |

## Estructura

```
app/src/main/java/com/curso/android/module5/aichef/
├── MainActivity.kt      # UI Compose: TextField + Button + estado
├── ChatViewModel.kt     # Llamada a Gemini vía Firebase AI Logic
└── theme/               # Theme/Color/Typography Material 3
```

## Setup (con tu propio proyecto Firebase)

Esta guía es para que **cualquiera** pueda clonar el repo y correrlo con su propio proyecto Firebase. Tarda ~10 minutos.

### Requisitos previos

- Android Studio (versión actual) y JDK 17.
- Una cuenta de Google para acceder a [Firebase Console](https://console.firebase.google.com/).
- Un emulador Android API 24+ o un device físico.

### 1. Clonar el repo

```bash
git clone https://github.com/ykro/android-gemini-poc.git
cd android-gemini-poc
```

### 2. Crear tu proyecto Firebase

1. Entra a [Firebase Console](https://console.firebase.google.com/) → **Add project** → ponle un nombre (p. ej. `mi-gemini-poc`). No necesitas Google Analytics.

### 3. Registrar la app Android en ese proyecto

1. En la consola, dentro de tu proyecto, click el ícono **Android** (Add app).
2. **Android package name**: usa `com.curso.android.module5.aichef` (es lo más fácil — no necesitas tocar nada del código).
   - *(Alternativa)*: si prefieres tu propio package, ponlo aquí y luego cambia `namespace` y `applicationId` en `app/build.gradle.kts` para que coincida.
3. Skippea SHA-1 por ahora (no es necesario para AI Logic en debug).
4. Click **Register app**.

### 4. Descargar `google-services.json`

1. Descarga el archivo `google-services.json` que la consola te ofrece.
2. Colócalo en `app/google-services.json` dentro del proyecto clonado.
3. Este archivo **NO** está en el repo (`.gitignore`) porque es específico de cada proyecto Firebase.

### 5. Habilitar Firebase AI Logic

1. En la consola Firebase, menú lateral → **AI Logic** (también disponible en `https://console.firebase.google.com/project/<TU_PROJECT_ID>/ailogic`).
2. Click **Get started**.
3. Elige el provider **Gemini Developer API** (gratis, sin billing).
4. Sigue el flujo guiado — la consola habilita las APIs y crea internamente la Gemini API key del proyecto.

### 6. Habilitar y configurar App Check (requerido)

AI Logic exige App Check. Como estamos en debug, hay que registrar un *debug token*:

1. En la consola → **App Check** → selecciona tu app Android → **⋮** → **Manage debug tokens**.
2. Compila y corre la app por primera vez (`./gradlew installDebug` o desde Android Studio).
3. Abre **Logcat** y filtra por `DebugAppCheckProvider`. Verás algo como:
   ```
   D/DebugAppCheckProvider: Enter this debug secret into the allow list in
   the Firebase Console for your project: 12345678-1234-1234-1234-123456789abc
   ```
4. Copia ese UUID, vuelve a **Manage debug tokens** → **Add debug token** → pega el UUID y dale un nombre (p. ej. "mi-emulador").
5. Reinicia la app — ya pasa App Check y los requests a Gemini funcionan.

> Para release con Play Integrity (no necesario para POC) la app debe estar firmada y enrollada en Google Play Console.

### 7. Correr

Desde Android Studio le das Run, o por terminal:

```bash
./gradlew installDebug
adb shell am start -n com.curso.android.module5.aichef/.MainActivity
```

Escribe un prompt → presiona **Enviar a Gemini** → debería mostrar la respuesta del modelo en pocos segundos.

### Troubleshooting

| Síntoma | Causa probable |
|---|---|
| `firebase app check token is invalid` | No registraste el debug token (paso 6) o usaste el UUID equivocado. |
| `PERMISSION_DENIED` / `API not enabled` | Te saltaste el paso 5 (habilitar AI Logic). |
| `default FirebaseApp is not initialized` | Falta `google-services.json` en `app/` (paso 4). |
| `Package name doesn't match` al hacer build | El `applicationId` de `app/build.gradle.kts` no coincide con el package que registraste en Firebase. |

## Snippet clave (`ChatViewModel.kt`)

```kotlin
private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
    .generativeModel("gemini-3.1-flash-lite-preview")

fun send(prompt: String) {
    uiState = UiState.Loading
    viewModelScope.launch {
        uiState = runCatching { model.generateContent(prompt).text.orEmpty() }
            .fold(
                onSuccess = { UiState.Success(it.ifBlank { "(Respuesta vacía)" }) },
                onFailure = { UiState.Error(it.message ?: it::class.simpleName.orEmpty()) },
            )
    }
}
```

No hay ninguna API key de Gemini en el código: el SDK de Firebase AI Logic enruta la llamada usando la configuración de `google-services.json`.

## Notas para producción

Este es un POC; para una app real considera:
- **Firebase App Check** (Play Integrity) para evitar abuso del endpoint.
- **Firebase Remote Config** para no hardcodear el nombre del modelo.
- **AI monitoring** en la consola Firebase para métricas y debugging.
- Manejo de streaming (`generateContentStream`) para respuestas progresivas.
