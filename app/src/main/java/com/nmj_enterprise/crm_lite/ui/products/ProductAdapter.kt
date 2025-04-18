package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Product

class ProductAdapter(
    context: Context,
    products: List<Product>
) : ArrayAdapter<Product>(context, R.layout.item_product, products) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_product, parent, false)

        val product = getItem(position)

        val tvName = view.findViewById<TextView>(R.id.tv_product_name)
        val tvPrice = view.findViewById<TextView>(R.id.et_product_price)

        tvName.text = product?.name ?: ""
        tvPrice.text = "€%.2f".format(product?.price ?: 0.0)


        return view
    }
}
