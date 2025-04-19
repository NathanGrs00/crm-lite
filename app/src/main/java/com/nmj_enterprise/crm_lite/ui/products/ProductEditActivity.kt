package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.databinding.ActivityProductEditBinding
import com.nmj_enterprise.crm_lite.model.Product

class ProductEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductEditBinding
    private var currentProduct: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val productId = intent.getStringExtra("product_id")

        if (productId == null) {
            Toast.makeText(this, "Geen product geselecteerd", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Simuleer ophalen van product (vervang dit later met echte database/logica)
        currentProduct = getDummyProductById(productId)

        if (currentProduct != null) {
            // Vul de velden met de huidige gegevens
            binding.etProductName.setText(currentProduct!!.name)
            binding.etProductPrice.setText(currentProduct!!.price.toString())
            binding.tvDescriptionInfo.setText(currentProduct!!.description)
        }

        binding.ivBackButton.setOnClickListener {
            finish()
        }

        binding.ivSave.setOnClickListener {
            // Verwerk de wijzigingen
            val updatedName = binding.etProductName.text.toString()
            val updatedPrice = binding.etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
            val updatedDescription = binding.tvDescriptionInfo.text.toString()

            if (updatedName.isNotEmpty()) {
                // Update de productgegevens
                currentProduct?.name = updatedName
                currentProduct?.price = updatedPrice
                currentProduct?.description = updatedDescription

                // Geef de gewijzigde productgegevens door naar het fragment
                val resultIntent = Intent().apply {
                    putExtra("updated_product", currentProduct)
                }
                setResult(RESULT_OK, resultIntent)
                finish()
                println("product bijgewerkt")
            } else {
                Toast.makeText(this, "Naam van het product kan niet leeg zijn", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDelete.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("deleted_product_id", currentProduct?.id)
            setResult(RESULT_OK, resultIntent)
            finish()
            println("product verwijderd")
        }
    }

    private fun getDummyProductById(id: String): Product? {
        val dummyProducts = listOf(
            Product("1", "u1", "Laptop", "14 inch, 16GB RAM", 899.99),
            Product("2", "u1", "Smartphone", "128GB opslag", 699.49),
            Product("3", "u2", "Toetsenbord", "Mechanisch, RGB", 89.90)
        )
        return dummyProducts.firstOrNull { it.id == id }
    }
}
