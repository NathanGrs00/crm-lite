package com.nmj_enterprise.crm_lite.ui.customers

import ProductAdapter
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.nmj_enterprise.crm_lite.databinding.FragmentProductsBinding
import com.nmj_enterprise.crm_lite.model.Product

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        // Dummy lijst met Producten
        val products = listOf(
            Product(id = "1", userId = "u1", name = "Laptop", description = "14 inch, 16GB RAM", price = 899.99),
            Product(id = "2", userId = "u1", name = "Smartphone", description = "128GB opslag", price = 699.49),
            Product(id = "3", userId = "u2", name = "Toetsenbord", description = "Mechanisch, RGB", price = 89.90)
        )

        // Adapter gebruiken om de producten te tonen
        val adapter = ProductAdapter(requireContext(), products)
        binding.lvProducts.adapter = adapter

        binding.lvProducts.setOnItemClickListener { _, _, position, _ ->
            adapter.setSelectedPosition(position)
        }

        binding.btnNewProduct.setOnClickListener {
            // TODO: open lege editpagina of nieuw product flow
        }

        binding.btnEdit.setOnClickListener {
            val selectedProduct = adapter.getSelectedProduct()
            if (selectedProduct != null) {
                val intent = Intent(requireContext(), ProductEditActivity::class.java)
                intent.putExtra("product_id", selectedProduct.id)
                startActivity(intent)
            } else {
                Toast.makeText(context, "Selecteer eerst een product", Toast.LENGTH_SHORT).show()
            }
        }

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
