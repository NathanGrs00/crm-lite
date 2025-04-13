package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R

class CustomerAdapter(context: Context) : ArrayAdapter<String>(context, 0) {

    // Hardcoded lijst van klantnamen
    private val customerNames = listOf("S. van Wiers", "D. van Dijk")

    // Hardcoded lijst van profielfoto's (verwijs naar je drawable resources)
    private val customerImages = listOf(
        R.drawable.test_image_user,  // Vervang met je eigen drawable
        R.drawable.test_image_user   // Vervang met je eigen drawable
    )

    override fun getCount(): Int {
        return customerNames.size
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_customer,  // We maken dit layout bestand hierna
            parent,
            false
        )

        val customerName = view.findViewById<TextView>(R.id.tv_customer_name)
        val customerImage = view.findViewById<ImageView>(R.id.iv_customer_image)

        customerName.text = customerNames[position]
        customerImage.setImageResource(customerImages[position])

        return view
    }
}