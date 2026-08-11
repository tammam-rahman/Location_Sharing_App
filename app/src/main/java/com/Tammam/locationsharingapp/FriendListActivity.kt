package com.Tammam.locationsharingapp

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.PopupMenu
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.Tammam.locationsharingapp.databinding.ActivityFriendListBinding
import com.google.firebase.auth.FirebaseAuth

class FriendListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFriendListBinding
    private val viewModel: FriendListViewModel by viewModels()
    private lateinit var adapter: FriendListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFriendListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = FriendListAdapter(emptyList())
        binding.rvFriends.layoutManager = LinearLayoutManager(this)
        binding.rvFriends.adapter = adapter

        viewModel.users.observe(this) { users ->
            adapter.updateData(users)
        }

        viewModel.fetchUsers()

        binding.fabMenu.setOnClickListener {
            showOptionsMenu()
        }
    }

    private fun showOptionsMenu() {
        val popup = PopupMenu(this, binding.fabMenu)
        popup.menu.add("My Profile")
        popup.menu.add("Show users on Map")
        popup.menu.add("Logout")

        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "My Profile" -> startActivity(Intent(this, MyProfileActivity::class.java))
                "Show users on Map" -> startActivity(Intent(this, GoogleMapActivity::class.java))
                "Logout" -> {
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                }
            }
            true
        }
        popup.show()
    }
}
