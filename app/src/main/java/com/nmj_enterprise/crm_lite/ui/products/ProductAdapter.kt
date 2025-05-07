package com.nmj_enterprise.crm_lite.ui.products

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Product

class ProductAdapter(
    private val ctx: Context,
    private var products: MutableList<Product>,
    private val onProductSelected: (Product?) -> Unit // Callback voor geselecteerd product
) : ArrayAdapter<Product>(ctx, R.layout.item_product, products) {

    private var selectedPosition: Int = -1 // -1 betekent geen selectie

    fun updateList(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }

    fun getSelectedProduct(): Product? {
        // Als het geselecteerde product niet -1 is, geef het product op die positie terug
        return if (selectedPosition != -1) products[selectedPosition] else null
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_product, parent, false)

        val product = getItem(position)

        val tvName = view.findViewById<TextView>(R.id.tv_product_name)
        val tvPrice = view.findViewById<TextView>(R.id.et_product_price)

        tvName.text = product?.name ?: ""
        tvPrice.text = "€%.2f".format(product?.price ?: 0.0)

        val purpleColor = ContextCompat.getColor(context, R.color.secondary_purple_light)

        // Highlight selectie met randje
        if (position == selectedPosition) {
            view.setBackgroundResource(R.drawable.selected_border)
        } else {
            view.setBackgroundColor(purpleColor)
        }

        // Wanneer de view is geklikt, wordt de geselecteerde positie bijgewerkt
        view.setOnClickListener {
            // Als de gebruiker klikt op dezelfde positie, deselecteer dan
            // anders selecteer de nieuwe positie
            selectedPosition = if (position == selectedPosition) -1 else position
            notifyDataSetChanged()
            // Roep de callback aan met het geselecteerde product
            onProductSelected(getSelectedProduct())
        }

        return view
    }
}
