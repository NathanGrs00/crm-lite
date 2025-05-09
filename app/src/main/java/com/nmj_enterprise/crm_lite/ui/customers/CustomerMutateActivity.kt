package com.nmj_enterprise.crm_lite.ui.customers

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

// Klasse om de klantgegevens te muteren (toevoegen of bewerken).
class CustomerMutateActivity : AppCompatActivity(){
    private var toast = ToastMakerUtils
    // Initialiseer de variabelen met een lateinit keyword.
    // Dit is gedaan om de velden niet gelijk te hoeven initialiseren.
    private lateinit var ivProfilePicture: ImageView
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var etKVK: EditText
    private lateinit var etAddress: EditText
    private lateinit var etHouseNumber: EditText
    private lateinit var etPostalCode: EditText
    private lateinit var etPlace: EditText
    private lateinit var etCountry: EditText
    private lateinit var spPaymentMethod: Spinner
    private lateinit var loadingDialog: LoadingScreenService

    // notes is een nullable variabele omdat het niet verplicht is om notities toe te voegen.
    private var notes: String? = null
    // userId is de instantie van de FirebaseAuth klasse die de huidige gebruiker ophaalt.
    // We stellen de uid gelijk aan de id van de gebruiker, die gebruikt wordt voor ophalen van data.
    private var userId = FirebaseAuth.getInstance().uid!!

    // ImagePickerService is een klasse die afbeeldingen managed.
    private var imagePickerService = ImagePickerService()

    // onCreate is de functie die wordt aangeroepen wanneer de activiteit wordt gemaakt.
    // de Bundle wordt gebruikt om de staat van de activiteit op te halen,
    // wanneer deze opnieuw wordt gemaakt.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setContentView stelt de layout in voor deze activiteit. (xml bestand)
        setContentView(R.layout.activity_customer_mutate)

        // Koppel de UI-elementen aan de variabelen.
        ivProfilePicture = findViewById(R.id.iv_profile_picture)
        etName = findViewById(R.id.et_customer_name)
        etPhone = findViewById(R.id.et_customer_phone)
        etEmail = findViewById(R.id.et_customer_email)
        etKVK = findViewById(R.id.et_customer_kvk)
        etAddress = findViewById(R.id.et_customer_address)
        etHouseNumber = findViewById(R.id.et_customer_house_number)
        etPostalCode = findViewById(R.id.et_customer_postalcode)
        etPlace = findViewById(R.id.et_customer_place)
        etCountry = findViewById(R.id.et_customer_country)
        spPaymentMethod = findViewById(R.id.sp_paymentmethod)

        // Boolean om te bepalen of de klant in edit mode is of niet.
        val editMode : Boolean = intent.getBooleanExtra("editMode", false)
        // De klant ID ophalen uit de intent.
        val customerId = intent.getStringExtra("customerId")

        // Maak een ArrayAdapter voor de spinner met de beschikbare betaalmethodes.
        val spAdapter = ArrayAdapter.createFromResource(
            // De context van de activiteit.
            this,
            // Voegt alle betaalmethodes toe aan de spinner.
            R.array.payment_methods,
            // De layout voor de spinner items.
            R.layout.spinner_item
        )
        // Stel de layout in voor de spinner.
        spPaymentMethod.adapter = spAdapter

        // Controleer of de gebruiker de klant aan het bewerken is en of er een klant is.
        if (editMode && customerId != null) {
            // Als er een klant is, haal dan de klantgegevens op.
            fetchCustomerData(customerId)
        }

        // -= Knoppen functionaliteit. =-
        // Haal de knoppen op uit de layout.
        val tvChangePhoto = findViewById<TextView>(R.id.tv_changephoto)
        // Voert de afbeelding kiezer functie uit als de 'knop' is ingedrukt.
        tvChangePhoto.setOnClickListener{
            imagePickerService.pickImage(this)
        }

        // Het opslaan van de klantgegevens.
        val ivSaveButton = findViewById<ImageView>(R.id.iv_save_button)
        val btnSave = findViewById<Button>(R.id.btn_save)
        ivSaveButton.setOnClickListener{
            saveCustomerData(editMode, customerId)
        }
        btnSave.setOnClickListener{
            saveCustomerData(editMode, customerId)
        }

        // Het annuleren van de klantgegevens.
        val ivCancelButton = findViewById<ImageView>(R.id.iv_back_button)
        val btnBack = findViewById<Button>(R.id.btn_cancel)
        ivCancelButton.setOnClickListener{
            cancelScreen()
        }
        btnBack.setOnClickListener{
            cancelScreen()
        }
    }

    // Functie om klantgegevens op te slaan.
    private fun saveCustomerData(editMode: Boolean, customerId: String?) {
        // Instantieer de LoadingScreenService om een laadscherm te tonen.
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        // Klantcontroller om klantgegevens op te slaan.
        val customerController = CustomerController(this)

        // Verkrijg de waarden van de EditText velden.
        val fullName = etName.text.toString()
        val email = etEmail.text.toString()
        val phone = etPhone.text.toString()
        val street = etAddress.text.toString()
        val houseNumber = etHouseNumber.text.toString()
        val place = etPlace.text.toString()
        val postalCode = etPostalCode.text.toString()
        val country = etCountry.text.toString()
        val kvkNumber = etKVK.text.toString()
        val paymentMethod = spPaymentMethod.selectedItem.toString()
        // De tag van de ImageView is de base64 string van de afbeelding.
        val logoUrl = ivProfilePicture.tag?.toString() ?: ""

        // Controleer of de gebruiker de klantgegevens aan het bewerken is of niet.
        if (editMode && customerId != null) {
            val customer = Customer(
                id = customerId,
                userId = userId,
                fullName = fullName,
                email = email,
                phone = phone,
                street = street,
                houseNumber = houseNumber,
                place = place,
                postalCode = postalCode,
                country = country,
                kvkNumber = kvkNumber,
                paymentMethod = paymentMethod,
                notes = notes ?: "", // Notities zijn optioneel.
                logoUrl = logoUrl
            )

            // Roep de updateCustomer functie aan om de klantgegevens bij te werken.
            customerController.updateCustomer(customer) { result ->
                // Controleer of de update succesvol was.
                result.onSuccess {
                    // Klantgegevens zijn succesvol opgeslagen.
                    toast.showShortToast(this,
                        "Klantgegevens zijn succesvol opgeslagen")
                    // Sluit het laadscherm en de activiteit.
                    loadingDialog.dismiss()
                    // Sluit de activiteit en ga terug naar het vorige scherm.
                    finish()
                }.onFailure {
                    // Fout bij het opslaan van klantgegevens.
                    toast.showShortToast(this,
                        "Fout bij het opslaan van klantgegevens: ${it.message}")
                    // Sluit het laadscherm.
                    loadingDialog.dismiss()
                }
            }
        } else {
            // Als de klant niet in edit mode is, voeg dan een nieuwe klant toe.
            customerController.addCustomer(
                // id is niet nodig, omdat het automatisch wordt gegenereerd.
                userId = userId,
                fullName = fullName,
                email = email,
                phone = phone,
                street = street,
                houseNumber = houseNumber,
                place = place,
                postalCode = postalCode,
                country = country,
                kvkNumber = kvkNumber,
                paymentMethod = paymentMethod,
                notes = notes ?: "",
                logoUrl = logoUrl
            ) { result -> // Callback voor het resultaat van het toevoegen van de klant.
                result.onSuccess {
                    // Klantgegevens zijn succesvol opgeslagen.
                    toast.showShortToast(this,
                        "Klantgegevens zijn succesvol opgeslagen")
                    // Sluit het laadscherm en de activiteit.
                    loadingDialog.dismiss()
                    // Sluit de activiteit en ga terug naar het vorige scherm.
                    finish()
                }.onFailure { exception ->
                    // Fout bij het opslaan van klantgegevens.
                    toast.showShortToast(this,
                        "Fout bij het opslaan van klantgegevens: ${exception.message}")
                    // Sluit het laadscherm.
                    loadingDialog.dismiss()
                }
            }
        }
    }

    // Functie om klantgegevens op te halen.
    private fun fetchCustomerData(customerId: String) {
        // Instantieer de LoadingScreenService om een laadscherm te tonen.
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        // Klantcontroller om klantgegevens op te halen.
        val customerController = CustomerController(this)
        // Roep de getCustomerById functie aan om de klantgegevens op te halen.
        customerController.getCustomerById(customerId) { result ->
            // Controleer of de klantgegevens succesvol zijn opgehaald.
            result.onSuccess { customer ->
                // Als de opgehaalde klantgegevens niet null zijn, vul dan de velden in.
                if (customer != null) {
                    etName.setText(customer.fullName)
                    etPhone.setText(customer.phone)
                    etEmail.setText(customer.email)
                    etKVK.setText(customer.kvkNumber)
                    etAddress.setText(customer.street)
                    etHouseNumber.setText(customer.houseNumber)
                    etPostalCode.setText(customer.postalCode)
                    etPlace.setText(customer.place)
                    etCountry.setText(customer.country)
                    // setSelection stelt de geselecteerde waarde in de spinner in.
                    spPaymentMethod.setSelection(
                        // Omdat we een StringArray gebruiken,
                        // zetten we de waarde in customer.paymentMethod in de spinner.
                        resources.getStringArray(R.array.payment_methods).indexOf(customer.paymentMethod)
                    )

                    // Controleer of de klant een logo heeft.
                    if (customer.logoUrl.isEmpty()) {
                        // Zo niet, zet dan een standaard afbeelding.
                        ivProfilePicture.setImageDrawable(
                            // ResourcesCompat haalt drawables op uit de resources.
                            // De foto die geselecteerd is, is een standaard afbeelding.
                            ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null)
                        )
                    } else {
                        // Als de klant een logo heeft, laad deze dan in de ImageView.
                        // Een bitmap is een veld van pixels dat een afbeelding voorstelt.
                        // In dit geval wordt de base64 string omgezet naar een bitmap.
                        val bitmap = imagePickerService.loadImageFromBase64(customer.logoUrl)
                        // let is hetzelfde als if (bitmap != null),
                        // maar het verschil is dat je 'it' kan gebruiken in plaats van 'bitmap'
                        bitmap?.let {
                            // Glide is een bibliotheek voor het laden van afbeeldingen.
                            // it referereert naar de bitmap die we hebben geladen.
                            Glide.with(this).load(it).into(ivProfilePicture)
                        }
                    }

                    // Dit zorgt ervoor dat de userId en notes hetzelfde blijven.
                    // Dit wordt namelijk niet bewerkt op dit scherm.
                    userId = customer.userId
                    notes = customer.notes

                    // Sluit het laadscherm.
                    loadingDialog.dismiss()
            }
        }.onFailure {
            // Fout bij het ophalen van klantgegevens.
            toast.showShortToast(this,
                "Fout bij het ophalen van klantgegevens: ${it.message}")
                // Sluit het laadscherm.
                loadingDialog.dismiss()
            }
        }
    }

    // Functie om het scherm te annuleren.
    private fun cancelScreen() {
        // Bouwt een AlertDialog om de gebruiker te vragen of ze zeker weten dat ze willen annuleren.
        val builder = AlertDialog.Builder(this)
        // Stel de titel en het bericht in voor de AlertDialog.
        builder.setMessage("Weet je zeker dat je de wijzigingen wilt annuleren?")
            // Kan niet worden geannuleerd door op de achtergrond te klikken.
            .setCancelable(false)
            // Stel de positieve en negatieve knoppen in voor de AlertDialog.
            .setPositiveButton("Ja") { _, _ ->
                // Als de gebruiker op "Ja" klikt, sluit de activiteit en ga terug naar het vorige scherm.
                finish()
            }
            .setNegativeButton("Nee") { dialog, _ ->
                // Als de gebruiker op "Nee" klikt, sluit de AlertDialog.
                dialog.dismiss()
            }
        // Maak de AlertDialog aan en toon deze.
        val alert = builder.create()
        alert.show()
    }

    // Dit wordt uitgevoerd wanneer een activiteit een resultaat teruggeeft.
    // In dit geval is dat de afbeelding die is geselecteerd door de gebruiker.
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        // requestCode is de code die we hebben meegegeven aan de imagePickerService.
        // resultCode is de code die aangeeft of de activiteit succesvol was of niet.
        // data is de intent die de afbeelding bevat.
        super.onActivityResult(requestCode, resultCode, data)
        // Controleer of de requestCode de code die we hebben meegegeven aan de imagePickerService.
        // Controleer of de resultCode de code is die aangeeft dat de activiteit succesvol was.
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            // Stuur de data naar de imagePickerService om de afbeelding te verwerken.
            val result = imagePickerService.handleImageResult(contentResolver, data)
            // het resultaat wat je terugkrijgt is een paar van een bitmap en een base64 string.
            result?.let { (bitmap, base64String) ->
                // De bitmap gebruik je voor de afbeelding in de ImageView.
                ivProfilePicture.setImageBitmap(bitmap)
                // De base64 string geef je mee, zodat je deze kan opslaan in de database.
                ivProfilePicture.tag = base64String
            }
        }
    }
}