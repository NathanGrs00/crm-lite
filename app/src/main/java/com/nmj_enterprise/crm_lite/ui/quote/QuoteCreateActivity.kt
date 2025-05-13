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
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

class QuoteCreateActivity : AppCompatActivity() {

    // Controllers en binding
    private lateinit var binding: ActivityQuoteCreateBinding
    private val productController = ProductController(this)
    private val quoteController = QuoteController()

    // Adapters en variabelen
    private lateinit var productsAdapter: ArrayAdapter<String>
    private var availableProducts: List<Product> = emptyList()
    private var selectedProducts: BooleanArray = BooleanArray(0)
    private var currentCustomer: Customer? = null
    private var productQuantities: MutableMap<Product, Int> = mutableMapOf()

    // Utils
    private lateinit var loadingDialog: LoadingScreenService
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuoteCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val quoteName = intent.getStringExtra("QUOTE_NAME")
        if (quoteName != null) {
            binding.tvQuoteNumber.text = quoteName
        }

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

    // Functie om de producten op te halen
    private fun fetchProductsAndShowPopup() {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        // Controleer of de gebruiker is ingelogd
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is iets misgegaan bij het ophalen van de gebruiker.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        // Haal de producten op
        productController.getProductList(userId) { result ->
            result.onSuccess { products ->
                // Zet de resultaten om in de globale variabele
                availableProducts = products
                // Maak een Array met Boolean waarden voor de producten.
                // Dit is nodig om de geselecteerde producten bij te houden
                // De grootte van de array is gelijk aan het aantal producten
                selectedProducts = BooleanArray(products.size)
                showProductsPopup()
                loadingDialog.dismiss()

            }.onFailure {
                // Als er een fout optreedt, geef dan een foutmelding weer
                AlertDialog.Builder(this)
                    .setTitle("Foutmelding")
                    .setMessage("Er is iets misgegaan bij het ophalen van de producten.")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
            }
        }
    }

    // Functie om de popup weer te geven met de producten
    private fun showProductsPopup() {
        // inflater om de layout te laden, omdat er meerdere keren inflate nodig is
        val inflater = LayoutInflater.from(this)
        // Maak een view voor de popup
        val popupView = inflater.inflate(R.layout.popup_product_list, null)
        // Zoek de ListView op uit de popup layout
        val listView = popupView.findViewById<ListView>(R.id.product_list_popup)

        // Zer de namen van de producten in een array
        val productNames = availableProducts.map { it.name }.toTypedArray()
        // Maak een ArrayAdapter aan voor de ListView, met de productnamen
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, productNames)
        // Zet de adapter in de ListView
        listView.adapter = adapter

        // Hoeveelheid van elk product <Id, Aantal>
        val selectedQuantities = mutableMapOf<Product, Int>()

        // Als er op een product wordt geklikt,
        listView.setOnItemClickListener { _, _, position, _ ->
            // Sla het geselecteerde product op in een variable
            val product = availableProducts[position]
            // View om hoeveelheid te selecteren
            val dialogView = inflater.inflate(R.layout.dialog_quantity_picker, null)
            // Zoek de numberpicker op uit de dialog layout
            val numberPicker = dialogView.findViewById<NumberPicker>(R.id.number_picker)

            // Stel de eigenschappen van de numberpicker in
            numberPicker.minValue = 1
            numberPicker.maxValue = 50 // Maximaal 50 producten
            // Stel de waarde van de numberpicker in op de waarde die al is geselecteerd
            numberPicker.value = selectedQuantities[product] ?: 1

            // Laat de dialog zien met de numberpicker
            AlertDialog.Builder(this)
                .setTitle("Selecteer aantal voor: ${product.name}")
                .setView(dialogView)
                .setPositiveButton("OK") { _, _ ->
                    // Verander de waarde van de map met hoeveelheden,
                    // naar de waarde van de numberpicker
                    selectedQuantities[product] = numberPicker.value
                    // Roept de functie aan om de geselecteerde producten bij te werken
                    updateSelectedProducts(selectedQuantities)
                }
                .setNegativeButton("Annuleer", null)
                .show()
        }

        // Popup voor het selecteren van producten
        AlertDialog.Builder(this)
            .setTitle("Selecteer producten")
            .setView(popupView)
            .setPositiveButton("Klaar") { dialog, _ ->
                dialog.dismiss()
                // Als de gebruiker op "Klaar" klikt, sluit de popup
                // Roept de functie aan om de listview bij te werken.
                updateProductsListView()
            }
            .setNegativeButton("Annuleer") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // Functie om de klant dropdown weer te geven
    private fun showCustomerDropdown(anchor: View) {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        // Maak de layout beschikbaar voor de popup
        val popupView = LayoutInflater.from(this)
            .inflate(R.layout.popup_customer_list, null)
        // Zoek de ListView op uit de popup layout
        val listView = popupView.findViewById<ListView>(R.id.customer_list_popup)

        // Als de gebruiker niet is ingelogd, geef dan een foutmelding weer
        if (userId == null) {
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        // Haal de klanten op
        val customerController = CustomerController(this)
        customerController.getCustomerList(userId) { result ->
            // Als het ophalen lukt,
            result.onSuccess { customerList ->
                // En er zijn klanten gevonden,
                if (customerList.isNotEmpty()) {
                    // Maak array met de klantnamen
                    val customerNames = customerList.map { it.fullName }
                    // Maak een ArrayAdapter aan voor de ListView, met de klantnamen
                    val adapter =
                        ArrayAdapter(this, R.layout.list_item_customer, customerNames)
                    // Zet de adapter in de ListView
                    listView.adapter = adapter

                    // Dynamisch de popup-venstergrootte instellen
                    val popupWidth = (getSystem().displayMetrics.widthPixels * 0.8).toInt()
                    val popupHeight = (getSystem().displayMetrics.heightPixels * 0.4).toInt()

                    // Maak een PopupWindow aan met de opgegeven layout, breedte en hoogte
                    val popupWindow = PopupWindow(
                        popupView,
                        popupWidth,
                        popupHeight,
                        true
                    )

                    // Als er op een klant wordt geklikt,
                    listView.setOnItemClickListener { _, _, position, _ ->
                        // Sla de geselecteerde klant op in een variable
                        currentCustomer = customerList[position]
                        // Zet de naam van de klant in de TextView van de activiteit
                        binding.tvCustomer2.text = currentCustomer?.fullName
                        popupWindow.dismiss()
                    }

                    popupWindow.elevation = 10f
                    popupWindow.showAsDropDown(anchor)
                    // Sluit het laadvenster
                    loadingDialog.dismiss()
                } else {
                    // Als er geen klanten zijn gevonden, geef dan een foutmelding weer
                    ToastMakerUtils.showShortToast(this, "Geen klanten gevonden.")
                    // Sluit het laadvenster
                    loadingDialog.dismiss()
                }
            }.onFailure { // Als er een fout optreedt, geef dan een foutmelding weer
                ToastMakerUtils.showShortToast(this,
                    "Er is iets fout gegaan bij het laden van de klanten.")
                loadingDialog.dismiss()
            }
        }
    }

    // Functie om de geselecteerde producten bij te werken
    private fun updateSelectedProducts(selectedQuantities: Map<Product, Int>) {
        // Wis de huidige hoeveelheden Map.
        productQuantities.clear()
        // Voeg de nieuwe hoeveelheden toe aan de Map
        productQuantities.putAll(selectedQuantities)
        // Update de ListView met de nieuwe producten
        updateProductsListView()
    }

    // Functie om de ListView bij te werken met de geselecteerde producten
    private fun updateProductsListView() {
        // Wis de huidige adapter
        productsAdapter.clear()
        // Voor elke entry in de aantallen Map,
        productQuantities.forEach { (product, quantity) ->
            // Voeg het product toe aan de adapter met de naam, prijs en hoeveelheid
            // "%.2f" formatteert de prijs naar 2 decimalen
            productsAdapter.add("${product.name} - €${"%.2f".format(product.price)} x $quantity")
        }
        productsAdapter.notifyDataSetChanged()
    }

    // Functie om de offerte op te slaan
    private fun saveQuote() {
        // Instantieer het laadscherm
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

        // Controleer of de gebruiker is ingelogd
        if (userId == null) {
            // Als de gebruiker niet is ingelogd, geef dan een foutmelding weer
            AlertDialog.Builder(this)
                .setTitle("Foutmelding")
                .setMessage("Er is geen gebruiker ingelogd.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        // Controleer of er een klant is geselecteerd, zo niet, run de AlertDialog
        val customerId = currentCustomer?.id ?: run {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies een klant.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        // Controleer of er producten zijn geselecteerd, zo niet, run de AlertDialog
        if (productQuantities.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Oeps!")
                .setMessage("Kies minstens 1 product.")
                .setPositiveButton("OK", null)
                .show()
            loadingDialog.dismiss()
            return
        }

        // Pak de huidige datum
        val createdDate = Timestamp.now()
        val productQuantitiesById = productQuantities.mapKeys { it.key.id }

        // Roep de controllerfunctie aan om de offerte op te slaan
        // Geef de benodigde parameters door
        quoteController.addQuote(
            userId,
            customerId,
            "Standaard", // Offerte type is standaard, in de toekomst kan dit dynamisch worden.
            createdDate,
            productQuantitiesById,
            availableProducts.associateBy { it.id }
        ) { result ->
            result.onSuccess { savedQuote ->
                // Als het opslaan lukt, geef dan een succesmelding weer
                AlertDialog.Builder(this)
                    .setTitle("Success")
                    .setMessage("Offerte opgeslagen!")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
                // Roep de functie aan om de PDF te genereren en te verzenden
                // Klant kan niet null zijn, omdat we dit hebben gecontroleerd
                showPdf(currentCustomer!!, savedQuote)
            }.onFailure {
                // Als er een fout optreedt, geef dan een foutmelding weer
                AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Er ging iets mis bij het opslaan van de offerte.")
                    .setPositiveButton("OK", null)
                    .show()
                loadingDialog.dismiss()
            }
        }
    }

    // Functie om de PDF te genereren en te verzenden
    private fun showPdf(customer: Customer, quote: Quote) {
        // Instantieer het laadscherm
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

        val pdfController = PdfController()
        //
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