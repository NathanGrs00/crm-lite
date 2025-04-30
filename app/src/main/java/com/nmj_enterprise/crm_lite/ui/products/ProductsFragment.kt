package com.nmj_enterprise.crm_lite.ui.products

import ProductAdapter
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.nmj_enterprise.crm_lite.databinding.FragmentProductsBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.repository.ProductRepository
import androidx.appcompat.widget.SearchView


class ProductsFragment : Fragment() {
    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private val productRepository = ProductRepository()
    private lateinit var adapter: ProductAdapter
    private var productList = mutableListOf<Product>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ProductAdapter(requireContext(), emptyList())
        binding.lvProducts.adapter = adapter
        loadProducts() // Laad alle producten initieel

        // **Zoekknop klikhandler**
        binding.ivSearch.setOnClickListener {
            toggleSearchView() // Toon/verberg SearchView bij klik
        }

        // SearchView-logica
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                searchProducts(query)
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                if (newText.isEmpty()) {
                    loadProducts() // Herlaad alle producten bij lege zoekopdracht
                }
                return false
            }
        })

        binding.btnNewProduct.setOnClickListener {
            val intent = Intent(requireContext(), ProductEditActivity::class.java)
            startActivity(intent)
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
    }

    private fun toggleSearchView() {
        if (binding.searchView.visibility == View.VISIBLE) {
            binding.searchView.visibility = View.GONE
            binding.searchView.setQuery("", false) // Reset zoekopdracht
            loadProducts() // Herlaad volledige lijst
        } else {
            binding.searchView.visibility = View.VISIBLE
            binding.searchView.requestFocus() // Focus op de SearchView
        }
    }

    private fun searchProducts(query: String) {
        val userId = "current_user_id" // Vervang door echte user-ID
        productRepository.getProductByName(query, userId) { result ->
            result.onSuccess { products ->
                if (products.isNotEmpty()) {
                    adapter.clear()
                    adapter.addAll(products)
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(context, "Geen producten gevonden", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { exception ->
                Toast.makeText(context, "Fout bij zoeken: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadProducts() {
        val userId = "current_user_id" // Vervang door echte user-ID
        productRepository.getProductList(userId) { result ->
            result.onSuccess { products ->
                productList.clear()
                productList.addAll(products)
                adapter.clear()
                adapter.addAll(productList)
                adapter.notifyDataSetChanged()
            }.onFailure { exception ->
                Toast.makeText(context, "Fout bij laden: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }





    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
