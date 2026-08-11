package com.Tammam.locationsharingapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.Tammam.locationsharingapp.databinding.ItemFriendBinding

class FriendListAdapter(private var users: List<AppUser>) : RecyclerView.Adapter<FriendListAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFriendBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFriendBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        holder.binding.tvName.text = user.displayName ?: "Default User Name"
        holder.binding.tvEmail.text = user.userEmail
    }

    override fun getItemCount(): Int = users.size

    fun updateData(newUsers: List<AppUser>) {
        users = newUsers
        notifyDataSetChanged()
    }
}
