package com.Tammam.locationsharingapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _authState = MutableLiveData<Boolean>()
    val authState: LiveData<Boolean> = _authState

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _registrationSuccess = MutableLiveData<Boolean>()
    val registrationSuccess: LiveData<Boolean> = _registrationSuccess

    fun register(name: String, email: String, pass: String, lat: Double, lng: Double) {
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = auth.currentUser?.uid ?: ""
                saveUser(AppUser(userId, email, name, lat, lng))
            } else {
                _error.value = task.exception?.message ?: "Registration failed"
            }
        }
    }

    fun login(email: String, pass: String, lat: Double, lng: Double) {
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                updateLocation(lat, lng)
            } else {
                _error.value = task.exception?.message ?: "Login failed"
            }
        }
    }

    private fun saveUser(user: AppUser) {
        db.collection("AppUsers").document(user.userId).set(user).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _registrationSuccess.value = true
                auth.signOut()
            } else {
                _error.value = task.exception?.message ?: "Failed to save user"
            }
        }
    }

    private fun updateLocation(lat: Double, lng: Double) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("AppUsers").document(userId).update("latitude", lat, "longitude", lng)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = true
                } else {
                    _error.value = task.exception?.message ?: "Failed to update location"
                }
            }
    }
}
