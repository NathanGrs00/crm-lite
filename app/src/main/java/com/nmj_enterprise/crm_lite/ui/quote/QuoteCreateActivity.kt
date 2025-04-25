package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.PopupWindow
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.databinding.ActivityQuoteCreateBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.Customer

class QuoteCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteCreateBinding
    private var currentQuote: Quote = Quote()
    private lateinit var productsAdapter: ArrayAdapter<String> // Adapter voor de ListView
    private val productController = ProductController()

    //TODO: Verkrijg de userId van de ingelogde gebruiker, met sharedPreferences
    private val availableProducts = productController.getProductList("1")

    private val selectedProducts = BooleanArray(availableProducts.size)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuoteCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialiseer de adapter voor de producten ListView
        productsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1)
        binding.lvProducts.adapter = productsAdapter

        binding.ivDropdownCustomers.setOnClickListener {
            showCustomerDropdown(it)
        }

        binding.btnAddProducts.setOnClickListener {
            showProductsPopup()
        }

        binding.ivBackButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnSaveQuote.setOnClickListener {
            val quoteController = QuoteController()
            //TODO: Vervang userId, customerId en productList met dynamische waarden.
            quoteController.addQuote("1", "2", "Standaard", Timestamp.now(), emptyList()) { result ->
                if(result.isSuccess && result.getOrNull() != null) {
                    AlertDialog.Builder(this)
                        .setTitle("Success")
                        .setMessage("Offerte succesvol opgeslagen!")
                        .setPositiveButton("OK", null)
                        .show()
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("Offerte kon niet worden opgeslagen.")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
            //TODO: Vervang met een echte PDF-generatie functie.
            val pdfController = PdfController()
            //pdfController.generateAndSendQuote(
            //)
        }
    }

    private fun showProductsPopup() {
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

    private fun showCustomerDropdown(anchor: View) {
        val popupView = LayoutInflater.from(this).inflate(R.layout.popup_customer_list, null)
        val listView = popupView.findViewById<ListView>(R.id.customer_list_popup)

        val customers = loadDummyCustomers()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, customers.map { it.fullName })
        listView.adapter = adapter

        val popupWindow = PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true)

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedCustomer = customers[position]
            binding.tvCustomer2.text = selectedCustomer.fullName
            currentQuote = currentQuote.copy(customerId = selectedCustomer.id)
            popupWindow.dismiss()
        }

        popupWindow.elevation = 10f
        popupWindow.showAsDropDown(anchor)
    }

    private fun updateSelectedProducts() {
        // Update de quote met geselecteerde producten
        currentQuote = currentQuote.copy(
            productList = availableProducts.filterIndexed { index, _ ->
                selectedProducts[index]
            }
        )

        // Update de ListView
        updateProductsListView()

        // Bereken en toon totalen
        calculateAndShowTotals()
    }

    private fun updateProductsListView() {
        productsAdapter.clear()
        currentQuote.productList.forEach { product ->
            productsAdapter.add("${product.name} - €${"%.2f".format(product.price)}")
        }
        productsAdapter.notifyDataSetChanged()
    }

    private fun calculateAndShowTotals() {
        currentQuote = currentQuote.copy(
            subtotal = currentQuote.productList.sumOf { it.price },
            total = currentQuote.productList.sumOf { it.price } * 1.21
        )

        if (currentQuote.productList.isNotEmpty()) {
            val message = buildString {
                append("Geselecteerde producten:\n")
                currentQuote.productList.forEach {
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

    private fun loadDummyCustomers(): List<Customer> {
        return listOf(
            Customer(
                id = "customerA",
                userId = "user1",
                fullName = "Jan Jansen",
                email = "jan.jansen@example.com",
                phone = "+31612345678",
                street = "Hoofdstraat",
                houseNumber = "10A",
                place = "Amsterdam",
                postalCode = "1011AB",
                country = "Nederland",
                kvkNumber = "12345678",
                paymentMethod = "Factuur",
                notes = "Bel altijd voor 17:00.",
                logoUrl = "https://example.com/logo_jan.png"
            ),
            Customer(
                id = "customerB",
                userId = "user2",
                fullName = "Petra Pietersen",
                email = "petra.p@example.com",
                phone = "+31687654321",
                street = "Lindelaan",
                houseNumber = "22",
                place = "Rotterdam",
                postalCode = "3012CD",
                country = "Nederland",
                kvkNumber = null,
                paymentMethod = "Contant",
                notes = "Heeft voorkeur voor contante betaling.",
                logoUrl = "https://example.com/logo_petra.png"
            ),
            Customer(
                id = "customerC",
                userId = "user1",
                fullName = "Kees Koning",
                email = "kees.koning@example.com",
                phone = "+31699887766",
                street = "Stationsweg",
                houseNumber = "7B",
                place = "Utrecht",
                postalCode = "3511DC",
                country = "Nederland",
                kvkNumber = "87654321",
                paymentMethod = "iDEAL",
                notes = "Snelle betaler.",
                logoUrl = "https://example.com/logo_kees.png"
            )
        )
    }
}