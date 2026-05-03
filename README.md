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
| Modelo | `gemini-2.5-flash` |
| Backend | `GenerativeBackend.googleAI()` (Gemini Developer API) |

## Estructura

```
app/src/main/java/com/curso/android/module5/aichef/
├── MainActivity.kt      # UI Compose: TextField + Button + estado
├── ChatViewModel.kt     # Llamada a Gemini vía Firebase AI Logic
└── theme/               # Theme/Color/Typography Material 3
```

## Setup

1. **Clonar el repo.**
2. **Crear/usar un proyecto Firebase** y habilitar **AI Logic** con el provider *Gemini Developer API* (sin billing) en la [consola de Firebase](https://console.firebase.google.com/) → tu proyecto → **AI Logic** → **Get started**.
3. **Registrar la app Android** en ese proyecto Firebase con el package name `com.curso.android.module5.aichef` (o cambia `applicationId`/`namespace` en `app/build.gradle.kts` para que coincida con tu propio package).
4. **Descargar `google-services.json`** y colocarlo en `app/google-services.json`. **Este archivo NO está en el repo** (`.gitignore`) porque es específico de cada proyecto Firebase.
5. Abrir en **Android Studio** (o ejecutar `./gradlew assembleDebug`) y correr en emulador o device.

## Snippet clave (`ChatViewModel.kt`)

```kotlin
private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
    .generativeModel("gemini-2.5-flash")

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
