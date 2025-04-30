package com.nmj_enterprise.crm_lite.ui.users

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User

class UserListAdapter(private val context: Context, private val users: MutableList<User>) : BaseAdapter() {
    private var selectedPosition = -1

    fun updateList(newList: List<User>) {
        users.clear()
        users.addAll(newList)
        notifyDataSetChanged()
    }

    fun setSelectedPosition(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    override fun getCount(): Int = users.size

    override fun getItem(position: Int): Any = users[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_user, parent, false)

        val ivProfile: ImageView = view.findViewById(R.id.iv_profile_picture)
        val tvName: TextView = view.findViewById(R.id.tv_username)

        val user = users[position]
        tvName.text = user.companyName

        if (user.logoUrl.isNotEmpty()) {
            Glide.with(context)
                .load(user.logoUrl)
                .placeholder(R.drawable.test_image_user)
                .into(ivProfile)
        } else {
            ivProfile.setImageResource(R.drawable.test_image_user)
        }

        // Markeer het item als geselecteerd
        view.isActivated = position == selectedPosition

        return view
    }
}