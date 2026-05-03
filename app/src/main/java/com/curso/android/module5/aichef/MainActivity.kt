package com.curso.android.module5.aichef

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.curso.android.module5.aichef.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { MyApplicationTheme { ChatScreen() } }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatScreen(viewModel: ChatViewModel = viewModel()) {
  var prompt by remember { mutableStateOf("Escribe un haiku sobre Android.") }
  val uiState = viewModel.uiState

  Scaffold(topBar = { TopAppBar(title = { Text("Gemini POC") }) }) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedTextField(
        value = prompt,
        onValueChange = { prompt = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Tu prompt") },
        minLines = 2,
      )
      Button(
        onClick = { viewModel.send(prompt) },
        enabled = prompt.isNotBlank() && uiState !is UiState.Loading,
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Enviar a Gemini") }

      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        when (val s = uiState) {
          UiState.Idle -> Text("Escribe un prompt y presiona Enviar.", style = MaterialTheme.typography.bodyMedium)
          UiState.Loading -> CircularProgressIndicator()
          is UiState.Success -> Text(s.text, style = MaterialTheme.typography.bodyLarge)
          is UiState.Error -> Text("Error: ${s.message}", color = MaterialTheme.colorScheme.error)
        }
      }
    }
  }
}
