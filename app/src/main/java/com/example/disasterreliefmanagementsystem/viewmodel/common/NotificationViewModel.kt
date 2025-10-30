package com.example.disasterreliefmanagementsystem.viewmodel.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : ViewModel() {

    fun subscribeToTopic(topic: String) {
        messaging.subscribeToTopic(topic)
    }

    fun sendNotificationToTopic(title: String, message: String, topic: String) {
        val data = mapOf(
            "title" to title,
            "body" to message,
            "topic" to topic,
            "timestamp" to System.currentTimeMillis()
        )
        firestore.collection("notifications").add(data)
    }

    fun getNotifications(onResult: (List<Map<String, Any>>) -> Unit) {
        firestore.collection("notifications")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val notifications = snapshot?.documents?.mapNotNull { it.data } ?: emptyList()
                onResult(notifications)
            }
    }
}
