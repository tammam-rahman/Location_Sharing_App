package com.Tammam.locationsharingapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

class FriendListViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _users = MutableLiveData<List<AppUser>>()
    val users: LiveData<List<AppUser>> = _users

    fun fetchUsers() {
        db.collection("AppUsers").addSnapshotListener { value, error ->
            if (error != null) return@addSnapshotListener
            val userList = value?.toObjects(AppUser::class.java) ?: emptyList()
            _users.value = userList
        }
    }
}
