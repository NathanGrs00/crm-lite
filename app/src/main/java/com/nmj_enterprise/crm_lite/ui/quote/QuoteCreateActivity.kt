package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.PopupWindow
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.databinding.ActivityQuoteCreateBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.QuoteLine
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.UserRepository

class QuoteCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteCreateBinding
    private lateinit var productsAdapter: ArrayAdapter<String>
    private val productController = ProductController()
    private val quoteController = QuoteController()

    private var availableProducts: List<Product> = emptyList()
    private var selectedProducts: BooleanArray = BooleanArray(0)
    private var currentCustomer: Customer? = null
    private var selectedQuoteLines: MutableList<QuoteLine> = mutableListOf()
    val userId = FirebaseAuth.getInstance().currentUser?.uid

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
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is iets misgegaan bij het ophalen van de producten.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        productController.getProductList(userId) { result ->
            result.onSuccess { products ->
                availableProducts = products
                selectedProducts = BooleanArray(products.size)
                showProductsPopup()
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Foutmelding")
                    .setMessage("Er is iets misgegaan bij het ophalen van de producten.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun showProductsPopup() {
        val productNames =
            availableProducts.map { "${it.name} - €${"%.2f".format(it.price)}" }.toTypedArray()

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

        val customerController = CustomerController()
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val customerId = intent.getStringExtra("customerId")
        if (customerId != null) {
            customerController.getCustomerById(customerId) { result ->
                result.onSuccess { customer ->
                    if (customer != null) {
                        currentCustomer = customer
                        binding.tvCustomer2.text = customer.fullName
                    }
                }.onFailure {
                    Toast.makeText(this, "Fout bij het ophalen van klantgegevens", Toast.LENGTH_SHORT).show()
                }
            }
        }

        customerController.getCustomerList(userId) { result ->
            result.onSuccess { customerList ->
                if (customerList.isNotEmpty()) {
                    val customerNames = customerList.map { it.fullName }
                    val adapter =
                        ArrayAdapter(this, android.R.layout.simple_list_item_1, customerNames)
                    listView.adapter = adapter

                    val popupWindow = PopupWindow(
                        popupView,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        true
                    )

                    listView.setOnItemClickListener { _, _, position, _ ->
                        currentCustomer = customerList[position]
                        binding.tvCustomer2.text = currentCustomer?.fullName
                        popupWindow.dismiss()
                    }

                    popupWindow.elevation = 10f
                    popupWindow.showAsDropDown(anchor)
                } else {
                    Toast.makeText(this, "Geen klanten gevonden.", Toast.LENGTH_SHORT).show()
                }
            }.onFailure {
                Toast.makeText(
                    this,
                    "Er is iets fout gegaan bij het laden van de klanten.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateSelectedProducts() {
        selectedQuoteLines.clear()
        availableProducts.forEachIndexed { index, product ->
            if (selectedProducts[index]) {
                selectedQuoteLines.add(
                    QuoteLine(
                        productId = product.id,
                        quantity = 1,
                        unitPrice = product.price,
                        taxPercent = product.tax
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
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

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

        quoteController.addQuote(
            userId,
            customerId,
            "Standard",
            createdDate,
            selectedQuoteLines
        ) { result ->
            result.onSuccess { savedQuote ->
                AlertDialog.Builder(this)
                    .setTitle("Success")
                    .setMessage("Offerte opgeslagen!")
                    .setPositiveButton("OK", null)
                    .show()
                showPdf(currentCustomer!!, savedQuote)
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het opslaan van de offerte.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun showPdf(customer: Customer, quote: Quote) {
        val pdfController = PdfController()

        val productMap = availableProducts.associateBy { it.id }

        val userRepository = UserRepository()
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        userRepository.getUserById(userId) { result ->
            result.onSuccess {
                val user = it
                // Roep de controllerfunctie aan om de offerte te genereren en te verzenden
                pdfController.generateAndSendQuote(
                    this,
                    customer,
                    user,
                    quote,
                    productMap
                )
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het ophalen van de gebruiker.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }
}