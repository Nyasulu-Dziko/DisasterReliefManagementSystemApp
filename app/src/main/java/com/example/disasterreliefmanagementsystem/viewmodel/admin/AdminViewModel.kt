package com.example.disasterreliefmanagementsystem.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disasterreliefmanagementsystem.model.AppUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users: StateFlow<List<AppUser>> = _users

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchAllUsers()
    }

    /** 🔹 Fetch all users */
    fun fetchAllUsers() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val snapshot = firestore.collection("users").get().await()
                val userList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(AppUser::class.java)?.copy(uid = doc.id)
                }
                _users.value = userList
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** 🔹 Update user role */
    fun updateUserRole(uid: String, newRole: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                firestore.collection("users").document(uid)
                    .update("role", newRole).await()
                fetchAllUsers() // refresh
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** 🔹 Delete user */
    fun deleteUser(uid: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                firestore.collection("users").document(uid).delete().await()
                fetchAllUsers() // refresh
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }
}
