package com.example.shoutbox

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// Cztery stany listy (punkt 3.5 konspektu)
sealed interface MessagesUiState {
    data object Loading : MessagesUiState
    data class Success(val messages: List<Message>) : MessagesUiState
    data object Empty : MessagesUiState
    data class Error(val reason: String) : MessagesUiState
}

class MessagesViewModel : ViewModel() {

    var uiState by mutableStateOf<MessagesUiState>(MessagesUiState.Loading)
        private set

    // Pobranie w init: ViewModel przeżywa obrót telefonu,
    // więc obrót NIE powoduje ponownego żądania (punkt 7 celu laboratorium).
    init {
        loadMessages()
    }

    fun loadMessages() {
        uiState = MessagesUiState.Loading
        viewModelScope.launch {
            uiState = try {
                val messages = RetrofitClient.api.getMessages(last = 20)
                    .sortedByDescending { it.date }
                Log.d("Shoutbox", "Pobrano ${messages.size} wiadomości: $messages")
                if (messages.isEmpty()) MessagesUiState.Empty
                else MessagesUiState.Success(messages)
            } catch (e: Exception) {
                Log.e("Shoutbox", "Błąd pobierania wiadomości", e)
                MessagesUiState.Error(e.message ?: "nieznany błąd")
            }
        }
    }
}