package com.Tammam.locationsharingapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyProfileViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableLiveData<AppUser>()
    val user: LiveData<AppUser> = _user

    private val _updateStatus = MutableLiveData<Boolean>()
    val updateStatus: LiveData<Boolean> = _updateStatus

    fun fetchUserData() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("AppUsers").document(userId).get().addOnSuccessListener { document ->
            val appUser = document.toObject(AppUser::class.java)
            appUser?.let { _user.value = it }
        }
    }

    fun updateDisplayName(name: String) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("AppUsers").document(userId).update("displayName", name)
            .addOnCompleteListener { task ->
                _updateStatus.value = task.isSuccessful
            }
    }
}
