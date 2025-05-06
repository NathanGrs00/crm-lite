package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.service.LoadingScreenService

// Scherm om de klantgegevens weer te geven.
class CustomerDetailsActivity : AppCompatActivity() {
    // Dit is de class om een laadscherm weer te geven.
    // Dit is een lateinit variabele, omdat we deze later in de onCreate() functie initialiseren.
    private lateinit var loadingDialog: LoadingScreenService
    // onCreate() is de functie die wordt aangeroepen wanneer het scherm wordt gemaakt.
    // savedInstanceState is een Bundle die de status van het scherm bevat.
    // De status is de informatie die het scherm heeft opgeslagen voordat het werd afgesloten of bewerkt is.
    override fun onCreate(savedInstanceState: Bundle?) {
        // super roept de onCreate() functie van de superklasse aan.
        // Hierin wordt de basisfunctionaliteit van het scherm ingesteld.
        super.onCreate(savedInstanceState)
        // Hier wordt het laadscherm ingesteld.
        loadingDialog = LoadingScreenService()
        // supportFragmentManager is een klasse die fragmenten beheert in een activiteit.
        // de tag "loading" is een unieke naam voor het laadscherm.
        loadingDialog.show(supportFragmentManager, "loading")
        // setContentView() stelt de lay-out in voor het scherm. Dit is het xml bestand.
        setContentView(R.layout.activity_customer_details)

        // De customerController wordt aangemaakt. Context is nodig om foutmeldingen te tonen.
        val customerController = CustomerController(this)
        // De getStringExtra is een functie die een string uit de intent haalt.
        // In dit geval is dat de customerId.
        val customerId = intent.getStringExtra("customerId") ?: ""

        // Hier wordt de getCustomerById gebruikt om vanuit de meegestuurde id een klant op te halen.
        customerController.getCustomerById(customerId) { result ->
            // Lambda notatie om te refereren naar het resultaat van de functie. (als callback)
            // De onSuccess() functie wordt aangeroepen als de klant is gevonden.
            result.onSuccess { customer -> // Lambda notatie die refereert naar de klant die is gevonden.
                // Kijkt of de gebruiker niet null is.
                // Dit is nodig, omdat ook al lukt het ophalen van de klant, het kan zijn dat deze niet bestaat.
                if (customer != null) {
                    // De klant is gevonden, nu kunnen we de gegevens weergeven.
                    loadCustomerDetails(customer)
                } else {
                    // De klant is niet gevonden, geef een foutmelding weer.
                    Toast.makeText(this, "Klant niet gevonden", Toast.LENGTH_SHORT).show()
                    // Dit is nodig om het laadscherm te sluiten.
                    loadingDialog.dismiss()
                }
                // De klant is niet gevonden, geef een foutmelding weer.
                }.onFailure {
                Toast.makeText(this, "Klant niet gevonden", Toast.LENGTH_SHORT).show()
                // Dit is nodig om het laadscherm te sluiten.
                loadingDialog.dismiss()
            }
        }

        // Vind de knop met de id iv_back_button en stel een kliklistener in.
        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener{
            // onBackPressedDispatcher is een klasse die de backknop afhandelt.
            // Dit is beter dan de finish() functie, omdat hier vanuit een fragment
            // naartoe wordt genavigeerd.
            onBackPressedDispatcher.onBackPressed()
        }
    }

    // Methode om de klantgegevens weer te geven.
    private fun loadCustomerDetails(customer: Customer) {
        // Deze zijn in variabele gezet, omdat ze later nodig zijn.
        // Maak een variabele om het KvK-nummer op te halen.
        val tvKvkNumber = findViewById<TextView>(R.id.tv_kvknumber)
        // Maak een variabele aan om het klantlogo op te halen.
        val ivCustomerLogo = findViewById<ImageView>(R.id.iv_profile_picture)

        // De pagina laden met de gegevens van de klant.
        // De text van de elementen wordt gelijkgesteld aan de gegevens van de klant.
        findViewById<TextView>(R.id.tv_customername).text = customer.fullName
        findViewById<TextView>(R.id.tv_email).text = customer.email
        findViewById<TextView>(R.id.tv_phone).text = customer.phone
        findViewById<TextView>(R.id.tv_address).text = customer.street
        findViewById<TextView>(R.id.tv_address_number).text = customer.houseNumber
        findViewById<TextView>(R.id.tv_postalcode).text = customer.postalCode
        findViewById<TextView>(R.id.tv_place).text = customer.place
        findViewById<TextView>(R.id.tv_country).text = customer.country
        tvKvkNumber.text = customer.kvkNumber
        findViewById<TextView>(R.id.tv_paymentmethod).text = customer.paymentMethod

        // Vervangt de placeholder met de echte afbeelding van de klant.
        if (customer.logoUrl.isNotEmpty()) {
            // Glide is een library voor het laden van afbeeldingen van een URL.
            Glide.with(this)
                // Laad de afbeelding van de URL.
                .load(customer.logoUrl)
                // Als de afbeelding niet kan worden geladen, gebruik dan de placeholder.
                .placeholder(R.drawable.test_image_user)
                // Als de afbeelding niet kan worden geladen, gebruik dan de foutafbeelding.
                .error(R.drawable.test_image_user)
                // Laad de afbeelding in de ImageView.
                .into(ivCustomerLogo)
        } else {
            // Als er geen afbeelding is, gebruik dan de placeholder.
            ivCustomerLogo.setImageResource(R.drawable.test_image_user)
        }

        // Verwijder de KVK layout als de klant geen KVK heeft.
        // Dit is gedaan, om geen leeg veld te tonen.
        val llCustomerKvk = findViewById<LinearLayout>(R.id.ll_kvknumber)
        // Als het KVK-nummer gelijk is aan de placeholder, verberg de layout.
        if (tvKvkNumber.text == "KVK-nummer") {
            // Verberg de layout met visibility.
            llCustomerKvk.visibility = LinearLayout.GONE
        }

        // --== Knoppen functionaliteit ==--
        // Vind de knop met de id iv_edit_button en stel een kliklistener in.
        val btnEdit = findViewById<ImageView>(R.id.iv_edit_button)
        btnEdit.setOnClickListener{
            // Intent is een klasse die een nieuwe activiteit start.
            val intent = Intent(this, CustomerMutateActivity::class.java)
            // Stuur de klantgegevens mee naar de volgende activiteit.
            intent.putExtra("customerId", customer.id)
            intent.putExtra("editMode", true)
            // Start de volgende activiteit.
            startActivity(intent)
        }

        // Vind de knop met de id iv_back_button en stel een kliklistener in.
        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        // Als de knop wordt ingedrukt, ga dan terug naar het vorige scherm.
        btnBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
        // Sluit het laadscherm.
        loadingDialog.dismiss()
    }
}