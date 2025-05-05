package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
import android.content.res.Resources.getSystem
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.NumberPicker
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
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService

class QuoteCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuoteCreateBinding
    private lateinit var productsAdapter: ArrayAdapter<String>
    private val productController = ProductController(this)
    private val quoteController = QuoteController()

    private var availableProducts: List<Product> = emptyList()
    private var selectedProducts: BooleanArray = BooleanArray(0)
    private var currentCustomer: Customer? = null
    private var productQuantities: MutableMap<String, Int> = mutableMapOf()
    private lateinit var loadingDialog: LoadingScreenService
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
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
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
                loadingDialog.dismiss()

            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Foutmelding")
                    .setMessage("Er is iets misgegaan bij het ophalen van de producten.")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
            }
        }
    }

    private fun showProductsPopup() {
        val inflater = LayoutInflater.from(this)
        val popupView = inflater.inflate(R.layout.popup_product_list, null)
        val listView = popupView.findViewById<ListView>(R.id.product_list_popup)

        val productNames = availableProducts.map { it.name }.toTypedArray()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, productNames)
        listView.adapter = adapter

        val selectedQuantities = mutableMapOf<String, Int>()

        listView.setOnItemClickListener { _, _, position, _ ->
            val product = availableProducts[position]
            val dialogView = inflater.inflate(R.layout.dialog_quantity_picker, null)
            val numberPicker = dialogView.findViewById<NumberPicker>(R.id.number_picker)

            numberPicker.minValue = 1
            numberPicker.maxValue = 50
            numberPicker.value = selectedQuantities[product.id] ?: 1

            AlertDialog.Builder(this)
                .setTitle("Selecteer aantal voor: ${product.name}")
                .setView(dialogView)
                .setPositiveButton("OK") { _, _ ->
                    selectedQuantities[product.id] = numberPicker.value
                    updateSelectedProducts(selectedQuantities)
                }
                .setNegativeButton("Annuleer", null)
                .show()
        }

        AlertDialog.Builder(this)
            .setTitle("Selecteer producten")
            .setView(popupView)
            .setPositiveButton("Klaar") { dialog, _ ->
                dialog.dismiss()
                updateProductsListView()
            }
            .setNegativeButton("Annuleer") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showCustomerDropdown(anchor: View) {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        val popupView = LayoutInflater.from(this).inflate(R.layout.popup_customer_list, null)
        val listView = popupView.findViewById<ListView>(R.id.customer_list_popup)

        val customerController = CustomerController(this)
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        customerController.getCustomerList(userId) { result ->

            result.onSuccess { customerList ->
                if (customerList.isNotEmpty()) {
                    val customerNames = customerList.map { it.fullName }
                    val adapter =
                        ArrayAdapter(this, R.layout.list_item_customer, customerNames)
                    listView.adapter = adapter

                    // Dynamisch de popup-venstergrootte instellen
                    val popupWidth = (getSystem().displayMetrics.widthPixels * 0.8).toInt()
                    val popupHeight = (getSystem().displayMetrics.heightPixels * 0.4).toInt()

                    val popupWindow = PopupWindow(
                        popupView,
                        popupWidth,
                        popupHeight,
                        true
                    )

                    listView.setOnItemClickListener { _, _, position, _ ->
                        currentCustomer = customerList[position]
                        binding.tvCustomer2.text = currentCustomer?.fullName
                        popupWindow.dismiss()
                    }

                    popupWindow.elevation = 10f
                    popupWindow.showAsDropDown(anchor)
                    loadingDialog.dismiss()
                } else {
                    Toast.makeText(this, "Geen klanten gevonden.", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()
                }
            }.onFailure {
                Toast.makeText(
                    this,
                    "Er is iets fout gegaan bij het laden van de klanten.",
                    Toast.LENGTH_SHORT
                ).show()
                loadingDialog.dismiss()
            }
        }
    }

    private fun updateSelectedProducts(selectedQuantities: Map<String, Int>) {
        productQuantities.clear()
        productQuantities.putAll(selectedQuantities)
        updateProductsListView()
    }

    private fun updateProductsListView() {
        productsAdapter.clear()
        productQuantities.forEach { (productId, quantity) ->
            val product = availableProducts.find { it.id == productId }
            product?.let {
                productsAdapter.add("${it.name} - €${"%.2f".format(it.price)} x $quantity")
            }
        }
        productsAdapter.notifyDataSetChanged()
    }

    private fun saveQuote() {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        val customerId = currentCustomer?.id ?: run {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies een klant.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        if (productQuantities.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies minstens 1 product.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        val productPrices = availableProducts.associate { it.id to it.price }
        val productTaxes = availableProducts.associate { it.id to it.taxPercent }

        val createdDate = Timestamp.now()

        quoteController.addQuote(
            userId,
            customerId,
            "Standaard",
            createdDate,
            productQuantities,
            productPrices,
            productTaxes
        ) { result ->
            result.onSuccess { savedQuote ->
                AlertDialog.Builder(this)
                    .setTitle("Success")
                    .setMessage("Offerte opgeslagen!")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
                showPdf(currentCustomer!!, savedQuote)
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het opslaan van de offerte.")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
            }
        }
    }

    private fun showPdf(customer: Customer, quote: Quote) {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

        val pdfController = PdfController()
        val productMap = availableProducts.associateBy { it.id }

        val userRepository = UserRepository()
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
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
                loadingDialog.dismiss()
            }.onFailure {
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het ophalen van de gebruiker.")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
            }
        }
    }
}