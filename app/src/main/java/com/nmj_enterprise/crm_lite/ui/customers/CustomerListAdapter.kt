package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.service.ImagePickerService

class CustomerListAdapter(
    context: Context,
    private val customers: MutableList<Customer>,
    private val onCustomerSelected: (Customer?) -> Unit
) : ArrayAdapter<Customer>(context, 0, customers) {

    private var selectedPostition: Int = -1

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_customer, parent, false)

        val customer = getItem(position) ?: return view
        val imagePickerService = ImagePickerService()

        val nameView = view.findViewById<TextView>(R.id.tv_customer_name)
        val imageView = view.findViewById<ImageView>(R.id.iv_customer_image)

        nameView.text = customer.fullName

        if (customer.logoUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.test_image_user)
        } else {
            val bitmap = imagePickerService.loadImageFromBase64(customer.logoUrl)
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap)
            } else {
                imageView.setImageResource(R.drawable.test_image_user)
            }
        }

        val purpleColor = ContextCompat.getColor(context, R.color.secondary_purple_light)

        if (position == selectedPostition) {
            view.setBackgroundResource(R.drawable.selected_border)
        } else
            view.setBackgroundColor(purpleColor)

        view.setOnClickListener{
            selectedPostition = position
            notifyDataSetChanged()
            onCustomerSelected(getSelectedCustomer())
        }

        return view
    }

    fun getSelectedCustomer(): Customer? {
        return if (selectedPostition != -1) getItem(selectedPostition) else null
    }
}