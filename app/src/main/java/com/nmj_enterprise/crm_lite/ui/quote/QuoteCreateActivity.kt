package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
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
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.databinding.ActivityQuoteCreateBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.QuoteLine
import com.nmj_enterprise.crm_lite.model.Customer

class QuoteCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteCreateBinding
    private lateinit var productsAdapter: ArrayAdapter<String>
    private val productController = ProductController()
    private val quoteController = QuoteController()

    private var availableProducts: List<Product> = emptyList()
    private var selectedProducts: BooleanArray = BooleanArray(0)
    private var currentCustomer: Customer? = null
    private var selectedQuoteLines: MutableList<QuoteLine> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuoteCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        productsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1)
        binding.lvProducts.adapter = productsAdapter

        binding.ivDropdownCustomers.setOnClickListener {
            showCustomerDropdown(it)
        }

        binding.btnAddProducts.setOnClickListener {
            fetchProductsAndShowPopup()
        }

        binding.ivBackButton.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnSaveQuote.setOnClickListener {
            saveQuote()
        }
    }

    private fun fetchProductsAndShowPopup() {
        val result = productController.getProductList("1")
        if (result.isSuccess) {
            val products = result.getOrNull() ?: emptyList()
            availableProducts = products
            selectedProducts = BooleanArray(products.size)
            showProductsPopup()
        } else {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is iets misgegaan bij het ophalen van de producten.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun showProductsPopup() {
        val productNames = availableProducts.map { "${it.name} - €${"%.2f".format(it.price)}" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Selecteer producten")
            .setMultiChoiceItems(productNames, selectedProducts) { _, which, isChecked ->
                selectedProducts[which] = isChecked
            }
            .setPositiveButton("Opslaan") { dialog, _ ->
                dialog.dismiss()
                updateSelectedProducts()
            }
            .setNegativeButton("Annuleren") { dialog, _ ->
                dialog.dismiss()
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
            currentCustomer = customers[position]
            binding.tvCustomer2.text = currentCustomer?.fullName
            popupWindow.dismiss()
        }

        popupWindow.elevation = 10f
        popupWindow.showAsDropDown(anchor)
    }

    private fun updateSelectedProducts() {
        selectedQuoteLines.clear()
        availableProducts.forEachIndexed { index, product ->
            if (selectedProducts[index]) {
                selectedQuoteLines.add(
                    QuoteLine(
                        productId = product.id,
                        quantity = 1, // Default quantity
                        unitPrice = product.price,
                        taxPercent = 21.0 // Default tax
                    )
                )
            }
        }
        updateProductsListView()
    }

    private fun updateProductsListView() {
        productsAdapter.clear()
        selectedQuoteLines.forEach { line ->
            val product = availableProducts.find { it.id == line.productId }
            product?.let {
                productsAdapter.add("${it.name} - €${"%.2f".format(it.price)}")
            }
        }
        productsAdapter.notifyDataSetChanged()
    }

    private fun saveQuote() {
        val userId = "1" // Replace with dynamic user ID
        val customerId = currentCustomer?.id ?: run {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies een klant.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        if (selectedQuoteLines.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies minstens 1 product.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val createdDate = Timestamp.now()
        quoteController.addQuote(userId, customerId, "Standard", createdDate, selectedQuoteLines) { result ->
            result.onSuccess {
                AlertDialog.Builder(this)
                    .setTitle("Success")
                    .setMessage("Offerte opgeslagen!")
                    .setPositiveButton("OK", null)
                    .show()
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het opslaan van de offerte.")
                    .setPositiveButton("OK", null)
                    .show()
            }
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
            )
        )
    }
}