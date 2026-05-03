package com.curso.android.module5.aichef

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch

sealed interface UiState {
  data object Idle : UiState
  data object Loading : UiState
  data class Success(val text: String) : UiState
  data class Error(val message: String) : UiState
}

class ChatViewModel : ViewModel() {

  private val model =
    Firebase.ai(backend = GenerativeBackend.googleAI())
      .generativeModel("gemini-3.1-flash-lite-preview")

  var uiState by mutableStateOf<UiState>(UiState.Idle)
    private set

  fun send(prompt: String) {
    uiState = UiState.Loading
    viewModelScope.launch {
      uiState =
        runCatching { model.generateContent(prompt).text.orEmpty() }
          .fold(
            onSuccess = { UiState.Success(it.ifBlank { "(Respuesta vacía)" }) },
            onFailure = { UiState.Error(it.message ?: it::class.simpleName.orEmpty()) },
          )
    }
  }
}
