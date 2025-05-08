package com.nmj_enterprise.crm_lite.ui.products

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.databinding.FragmentProductsBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.repository.ProductRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
import java.util.Locale

class ProductsFragment : Fragment() {
    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private val productRepository = ProductRepository()
    private lateinit var adapter: ProductAdapter
    private val originalProducts = mutableListOf<Product>()
    private val displayedProducts = mutableListOf<Product>()
    private var isSearchVisible = false
    private lateinit var loadingDialog: LoadingScreenService

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingDialog = LoadingScreenService()
        loadingDialog.show(parentFragmentManager, "loading")

        // Initialiseer de adapter met een lege lijst
        // De callback krijgt het geselecteerde product mee
        adapter = ProductAdapter(requireContext(), mutableListOf()) { selectedProduct ->
            // Als er geen product is geselecteerd, geef een melding weer
            if (selectedProduct == null) {
                ToastMakerUtils.showShortToast(requireContext(),
                    "Geen product geselecteerd")
            }
        }
        binding.lvProducts.adapter = adapter
        loadProducts() // Laad alle producten initieel
        setupUiListeners()
    }

    private fun setupUiListeners() {
        // Terugknop functionaliteit
        binding.ivBackButton.setOnClickListener {
            if (isSearchVisible) {
                resetSearchState()
            } else {
                parentFragmentManager.popBackStack()
            }
        }

        // Zoekknop functionaliteit
        binding.ivSearchButton2.setOnClickListener {
            showSearchView()
        }

        // Functionaliteit van de zoekbalk
        binding.svSearchProducts.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterProducts(newText)
                return true
            }
        })

        binding.svSearchProducts.setOnCloseListener {
            resetSearchState()
            true
        }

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
                ToastMakerUtils.showShortToast(requireContext(),
                    "Selecteer eerst een product")
            }
        }
    }

    // Maak zoekbalk zichtbaar en focus erop
    private fun showSearchView() {
        binding.svSearchProducts.visibility = View.VISIBLE
        binding.svSearchProducts.requestFocus()
        isSearchVisible = true
        binding.ivSearchButton2.visibility = View.GONE // Verberg de zoekknop bij klikken erop
    }

    // Verberg zoekveld en herstel de lijst
    private fun resetSearchState() {
        binding.svSearchProducts.setQuery("", false)
        binding.svSearchProducts.visibility = View.GONE
        binding.svSearchProducts.clearFocus()
        isSearchVisible = false
        binding.ivSearchButton2.visibility = View.VISIBLE // Toon de zoekknop weer
        adapter.updateList(originalProducts) // Gebruik updateList om de lijst te herstellen
    }

    private fun filterProducts(query: String?) {
        val searchQuery = query?.trim() ?: ""

        val filteredList = if (searchQuery.isEmpty()) {
            originalProducts
        } else {
            val lowerCaseQuery = searchQuery.lowercase(Locale.ROOT)
            originalProducts.filter { product ->
                product.name.lowercase(Locale.ROOT).contains(lowerCaseQuery)
            }
        }
        adapter.updateList(filteredList) // Gebruik updateList om de gefilterde lijst weer te geven
    }

    private fun loadProducts() {
        val userId = FirebaseAuth.getInstance().uid
        if (userId == null) {
            ToastMakerUtils.showShortToast(requireContext(),
                "Fout bij het ophalen van de gebruiker")
            return
        }
        productRepository.getProductList(userId) { result ->
            result.onSuccess { products ->
                originalProducts.clear()
                originalProducts.addAll(products)
                displayedProducts.clear()
                displayedProducts.addAll(originalProducts)
                adapter.updateList(originalProducts) // Gebruik updateList om de initiële lijst te laden
                loadingDialog.dismiss()
            }.onFailure { exception ->
                ToastMakerUtils.showShortToast(requireContext(),
                    "Fout bij het laden van producten: ${exception.message}")
                loadingDialog.dismiss()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadProducts() // Herlaad de producten wanneer het fragment wordt hervat
    }

    // Zorg ervoor dat de binding wordt opgeruimd om geheugenlekken te voorkomen
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}