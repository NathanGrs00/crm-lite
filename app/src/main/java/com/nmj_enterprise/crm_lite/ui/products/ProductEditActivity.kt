package com.nmj_enterprise.crm_lite.ui.products

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.databinding.ActivityProductEditBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.service.LoadingScreenService


class ProductEditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductEditBinding
    private var currentProduct: Product? = null
    private val productController = ProductController(this)
    private lateinit var loadingDialog: LoadingScreenService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getStringExtra("product_id")

        if (productId != null) {
            loadingDialog = LoadingScreenService()
            loadingDialog.show(supportFragmentManager, "loading")
            // Editing existing product
            loadProduct(productId)
        } else {
            // Creating new product
            currentProduct = Product()
        }

        binding.ivBackButton.setOnClickListener {
            finish()
        }

        binding.ivSave.setOnClickListener {
            saveProduct()
        }

        binding.btnDelete.setOnClickListener {
            if (productId != null) {
                deleteProduct(productId)
            }
        }
    }

    private fun loadProduct(productId: String) {
        productController.getProductById(productId) { result ->
            result.onSuccess { product ->
                currentProduct = product
                binding.etProductName.setText(product.name)
                binding.etProductPrice.setText(product.price.toString())
                binding.etProductTax.setText(product.taxPercent.toString())
                binding.etDescriptionInfo.setText(product.description)
                loadingDialog.dismiss()
            }.onFailure { exception ->
                Toast.makeText(this, "Er is iets misgegaan bij het ophalen van het product: ${exception.message}", Toast.LENGTH_SHORT).show()
                loadingDialog.dismiss()
                finish()
            }
        }
    }

    private fun saveProduct() {
        // Start het laadscherm
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        // Pak de waarden uit de invoervelden, .trim om spaties te verwijderen
        val name = binding.etProductName.text.toString().trim()
        // Vervang komma's door punten in de prijsinvoer, voor berekeningen
        val priceString = binding.etProductPrice.text
            .toString()
            .replace(",",".")
            .trim()
        // toDoubleOrNull() om te controleren of de invoer een geldig getal is
        val price = priceString.toDoubleOrNull() ?: 0.0
        val description = binding.etDescriptionInfo.text.toString().trim()
        val taxString = binding.etProductTax.text.toString().trim()
        val taxDouble = taxString.toDoubleOrNull() ?: 0.0

        // Haal de gebruikers-ID op
        val userId = FirebaseAuth.getInstance().uid

        // Als de gebruikers-ID null is, geef een foutmelding weer
        if (userId == null) {
            Toast.makeText(this, "Fout bij het ophalen van de gebruiker", Toast.LENGTH_SHORT).show()
            return
        }

        currentProduct?.let { product ->
            // Haal het product-ID op uit de intent
            val productId = intent.getStringExtra("product_id")
            // Als het productId niet leeg is, stel het in
            if (productId != null) {
                product.id = productId
            }
            product.name = name
            product.price = price
            product.description = description
            product.taxPercent = taxDouble

            if (product.id.isEmpty()) {
                // Nieuw product aanmaken
                productController.addProduct(userId, name, description, price, taxDouble) { result ->
                    result.onSuccess {
                        Toast.makeText(this, "Product toegevoegd", Toast.LENGTH_SHORT).show()
                        loadingDialog.dismiss()
                        finish()
                    }.onFailure { exception ->
                        Toast.makeText(this, "Er is iets misgegaan bij het toevoegen: ${exception.message}", Toast.LENGTH_SHORT).show()
                        loadingDialog.dismiss()
                    }
                }
            } else {
                // Bestaand product bijwerken
                productController.updateProduct(product) { result ->
                    result.onSuccess {
                        Toast.makeText(this, "Product bijgewerkt", Toast.LENGTH_SHORT).show()
                        loadingDialog.dismiss()
                        finish()
                    }.onFailure { exception ->
                        Toast.makeText(this, "Er is iets misgegaan bij het bewerken: ${exception.message}", Toast.LENGTH_SHORT).show()
                        loadingDialog.dismiss()
                    }
                }
            }
        }
    }

    private fun deleteProduct(productId: String) {
        productController.deleteProduct(productId) { result ->
            result.onSuccess {
                Toast.makeText(this, "Product verwijderd", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { exception ->
                Toast.makeText(this, "Er is iets misgegaan bij het verwijderen: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
