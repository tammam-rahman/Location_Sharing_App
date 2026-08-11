package com.Tammam.locationsharingapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.Tammam.locationsharingapp.databinding.ActivityMyProfileBinding

class MyProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private val viewModel: MyProfileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.user.observe(this) { user ->
            binding.tvProfileEmail.text = "Email: ${user.userEmail}"
            binding.tvLocation.text = "Location: ${user.latitude}, ${user.longitude}"
            binding.etDisplayName.setText(user.displayName)
        }

        viewModel.updateStatus.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.fetchUserData()

        binding.btnUpdateProfile.setOnClickListener {
            val name = binding.etDisplayName.text.toString()
            if (name.isNotEmpty()) {
                viewModel.updateDisplayName(name)
            }
        }
    }
}
