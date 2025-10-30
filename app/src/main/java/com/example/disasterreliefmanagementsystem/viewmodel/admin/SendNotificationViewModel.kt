package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.functions.FirebaseFunctions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SendNotificationViewModel @Inject constructor(
    private val functions: FirebaseFunctions
) : ViewModel() {

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending

    private val _success = MutableStateFlow(false)
    val success: StateFlow<Boolean> = _success

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    fun sendNotification(title: String, body: String, topic: String) {
        if (title.isBlank() || body.isBlank() || topic.isBlank()) {
            _error.value = "All fields are required."
            return
        }

        _isSending.value = true
        _success.value = false
        _error.value = ""

        viewModelScope.launch {
            try {
                val data = hashMapOf(
                    "title" to title,
                    "body" to body,
                    "topic" to topic
                )

                val result = functions
                    .getHttpsCallable("sendNotificationToTopic")
                    .call(data)
                    .continueWith { task -> task.result?.data as Map<*, *>? }

                if (result != null) {
                    _success.value = true
                } else {
                    _error.value = "Failed to send notification."
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isSending.value = false
            }
        }
    }
}
