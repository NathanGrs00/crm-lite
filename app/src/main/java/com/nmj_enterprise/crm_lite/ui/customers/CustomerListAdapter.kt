package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Customer

class CustomerListAdapter(
    context: Context,
    private val customers: MutableList<Customer>
) : ArrayAdapter<Customer>(context, 0, customers) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_customer, parent, false)

        val customer = getItem(position) ?: return view

        val nameView = view.findViewById<TextView>(R.id.tv_customer_name)
        val imageView = view.findViewById<ImageView>(R.id.iv_customer_image)

        nameView.text = customer.fullName

        Glide.with(context)
            .load(customer.logoUrl.ifEmpty { null })
            .placeholder(R.drawable.test_image_user)
            .into(imageView)

        return view
    }
}