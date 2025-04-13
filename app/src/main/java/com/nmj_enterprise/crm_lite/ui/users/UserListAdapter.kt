package com.nmj_enterprise.crm_lite.ui.users

import com.bumptech.glide.Glide
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User

class UserListAdapter(private val users: List<User>) :
    RecyclerView.Adapter<UserListAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProfile: ImageView = itemView.findViewById(R.id.iv_profile_picture)
        val tvName: TextView = itemView.findViewById(R.id.tv_username)
        // Voeg eventueel meer views toe als je meer velden wilt tonen
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvName.text = user.companyName // Gebruik companyName in plaats van name

        // Profielfoto laden (gebruik logoUrl als die bestaat)
        if (user.logoUrl.isNotEmpty()) {
            // Gebruik Glide of Picasso voor netwerkafbeeldingen
            Glide.with(holder.itemView.context)
                .load(user.logoUrl)
                .placeholder(R.drawable.test_image_user)
                .into(holder.ivProfile)
        } else {
            holder.ivProfile.setImageResource(R.drawable.test_image_user)
        }
    }

    override fun getItemCount() = users.size
}


