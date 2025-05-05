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
import android.widget.Toast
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

class CustomerMutateActivity : AppCompatActivity(){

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

    private var notes: String? = null
    private var userId = FirebaseAuth.getInstance().uid

    private var imagePickerService = ImagePickerService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_mutate)

        // Initialiseer de EditText velden en de Spinner.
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

        // Voeg de custom layout toe samen met de lijst van betaalmethoden om de spinner te vullen.
        val spAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.payment_methods,
            R.layout.spinner_item
        )
        spPaymentMethod.adapter = spAdapter

        // Controleer of de klant in edit mode is en haal de klantgegevens op.
        if (editMode && customerId != null) {
            fetchCustomerData(customerId)
        }

        // Knoppen functionaliteit.
        val tvChangePhoto = findViewById<TextView>(R.id.tv_changephoto)
        tvChangePhoto.setOnClickListener{
            imagePickerService.pickImage(this)
        }

        val ivSaveButton = findViewById<ImageView>(R.id.iv_save_button)
        val btnSave = findViewById<Button>(R.id.btn_save)
        ivSaveButton.setOnClickListener{
            saveCustomerData(editMode, customerId)
        }
        btnSave.setOnClickListener{
            saveCustomerData(editMode, customerId)
        }

        val ivCancelButton = findViewById<ImageView>(R.id.iv_back_button)
        val btnBack = findViewById<Button>(R.id.btn_cancel)
        ivCancelButton.setOnClickListener{
            cancelScreen()
        }
        btnBack.setOnClickListener{
            cancelScreen()
        }
    }

    private fun saveCustomerData(editMode: Boolean, customerId: String?) {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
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
        val logoUrl = ivProfilePicture.tag?.toString() ?: ""

        if (editMode && customerId != null) {

            val customer = Customer(
                id = customerId,
                userId = userId ?: "",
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
            )

            customerController.updateCustomer(customer) { result ->
                result.onSuccess {
                    // Klantgegevens zijn succesvol opgeslagen.
                    Toast.makeText(this, "Klantgegevens zijn succesvol opgeslagen", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()
                    finish()
                }.onFailure {
                    Toast.makeText(this, "Fout bij het opslaan van klantgegevens: ${it.message}", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()
                }
            }
        } else {
            customerController.addCustomer(
                userId = userId ?: "",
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
            ) { result ->
                result.onSuccess {
                    // Klantgegevens zijn succesvol opgeslagen.
                    Toast.makeText(this, "Klantgegevens zijn succesvol opgeslagen", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()
                    finish()
                }.onFailure { exception ->
                    Toast.makeText(this, "Fout bij het opslaan van klantgegevens: ${exception.message}", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()

                }
            }
        }
    }

    // Functie om klantgegevens op te halen.
    private fun fetchCustomerData(customerId: String) {
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        val customerController = CustomerController(this)
        customerController.getCustomerById(customerId) { result ->
            result.onSuccess { customer ->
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
                    spPaymentMethod.setSelection(
                        resources.getStringArray(R.array.payment_methods).indexOf(customer.paymentMethod)
                    )

                    if (customer.logoUrl.isEmpty()) {
                        ivProfilePicture.setImageDrawable(
                            ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null)
                        )
                    } else {
                        val bitmap = imagePickerService.loadImageFromBase64(customer.logoUrl)
                        bitmap?.let {
                            Glide.with(this).load(it).into(ivProfilePicture)
                        }
                    }

                    userId = customer.userId
                    notes = customer.notes

                    loadingDialog.dismiss()
            }
        }.onFailure {
            Toast.makeText(this, "Fout bij het ophalen van klantgegevens: ${it.message}", Toast.LENGTH_SHORT).show()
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK) {
            val result = imagePickerService.handleImageResult(contentResolver, data)
            result?.let { (bitmap, base64String) ->
                ivProfilePicture.setImageBitmap(bitmap)
                ivProfilePicture.tag = base64String
            }
        }
    }
}