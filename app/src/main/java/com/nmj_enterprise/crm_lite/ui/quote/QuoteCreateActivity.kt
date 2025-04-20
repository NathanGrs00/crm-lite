package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.databinding.ActivityQuoteCreateBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote

class QuoteCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteCreateBinding
    private var currentQuote: Quote = Quote() // Houd de huidige offerte bij

    // Vervang de hardcoded strings met Product objecten
    private val availableProducts = listOf(
        Product(name = "Adviesgesprek", price = 49.99),
        Product(name = "Rapport", price = 249.99),
        Product(name = "Financiele audit", price = 329.99)
    )

    private val selectedProducts = BooleanArray(availableProducts.size)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuoteCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAddProducts.setOnClickListener {
            showProductsPopup()
        }
    }

    private fun showProductsPopup() {
        // Toon de productnamen in de dialog
        val productNames = availableProducts.map { "${it.name} ${it.price}" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Selecteer producten")
            .setMultiChoiceItems(productNames, selectedProducts) { _, which, isChecked ->
                selectedProducts[which] = isChecked
            }
            .setPositiveButton("Bevestigen") { dialog, _ ->
                dialog.dismiss()
                updateSelectedProducts()
            }
            .setNegativeButton("Annuleren") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .create()
            .apply {
                window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            .show()
    }

    private fun updateSelectedProducts() {
        // Update de quote met de geselecteerde producten
        currentQuote = currentQuote.copy(
            products = availableProducts.filterIndexed { index, _ ->
                selectedProducts[index]
            }
        )

        // Bereken subtotaal en totaal
        currentQuote = currentQuote.copy(
            subtotal = currentQuote.products.sumOf { it.price },
            total = currentQuote.products.sumOf { it.price } * 1.21 // Bijvoorbeeld 21% BTW
        )

        showSelectedProducts()
    }

    private fun showSelectedProducts() {
        if (currentQuote.products.isNotEmpty()) {
            val message = buildString {
                append("Geselecteerde producten:\n")
                currentQuote.products.forEach {
                    append("- ${it.name}: €${"%.2f".format(it.price)}\n")
                }
                append("\nSubtotal: €${"%.2f".format(currentQuote.subtotal)}")
                append("\nTotal (incl. BTW): €${"%.2f".format(currentQuote.total)}")
            }

            AlertDialog.Builder(this)
                .setTitle("Uw selectie")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        } else {
            AlertDialog.Builder(this)
                .setMessage("Geen producten geselecteerd")
                .setPositiveButton("OK", null)
                .show()
        }
    }
}