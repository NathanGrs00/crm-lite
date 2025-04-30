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
    private var products: MutableList<Product>
) : ArrayAdapter<Product>(ctx, R.layout.item_product, products) {

    fun updateList(newProducts: List<Product>) {
        products.clear()
        products.addAll(newProducts)
        notifyDataSetChanged()
    }

    private var selectedPosition: Int = -1

    fun setSelectedPosition(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    fun getSelectedProduct(): Product? {
        return if (selectedPosition != -1) getItem(selectedPosition) else null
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

        return view
    }
}
