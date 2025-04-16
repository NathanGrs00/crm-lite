package com.nmj_enterprise.crm_lite.ui.users

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.MainActivity
import com.nmj_enterprise.crm_lite.R

class UserMutateActivity : AppCompatActivity() {
    private lateinit var ivProfilePicture: ImageView
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var etWebsite: EditText
    private lateinit var etKVK: EditText
    private lateinit var etAddress: EditText
    private lateinit var etHouseNumber: EditText
    private lateinit var etPostalCode: EditText
    private lateinit var etPlace: EditText
    private lateinit var etCountry: EditText
    private lateinit var etIBAN: EditText
    private lateinit var etBTW: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_mutate)

        // Initialiseer de EditText velden en de Spinner.
        ivProfilePicture = findViewById(R.id.iv_profile_picture)
        etName = findViewById(R.id.et_user_name)
        etPhone = findViewById(R.id.et_user_phone)
        etEmail = findViewById(R.id.et_user_email)
        etWebsite = findViewById(R.id.et_user_website)
        etKVK = findViewById(R.id.et_user_kvk)
        etAddress = findViewById(R.id.et_user_address)
        etHouseNumber = findViewById(R.id.et_user_house_number)
        etPostalCode = findViewById(R.id.et_user_postalcode)
        etPlace = findViewById(R.id.et_user_place)
        etCountry = findViewById(R.id.et_user_country)
        etIBAN = findViewById(R.id.et_user_iban)
        etBTW = findViewById(R.id.et_user_btw)

        // Boolean om te bepalen of de gebruiker in edit mode is of niet.
        val editMode : Boolean = intent.getBooleanExtra("editMode", false)
        // De gebruiker ID ophalen uit de intent.
        val userId = intent.getStringExtra("userId")

        // Controleer of de gebruiker in edit mode is en haal de gebruikersgegevens op.
        if (editMode && userId != null) {
            fetchUserInfo(userId)
        }

        // Knoppen functionaliteit.
        val tvChangePhoto = findViewById<TextView>(R.id.tv_changephoto)
        tvChangePhoto.setOnClickListener{
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImageLauncher.launch(intent)
        }

        val ivSaveButton = findViewById<ImageView>(R.id.iv_save_button)
        val btnSave = findViewById<Button>(R.id.btn_save)
        ivSaveButton.setOnClickListener{
            //TODO: Sla de gebruikersgegevens op in de database. Eerst laten controleren.
            // Als alles goed is ingevuld:
            sendToMainActivity()
        }
        btnSave.setOnClickListener{
            //TODO : Sla de gebruikersgegevens op in de database.
            // Eerst laten controleren door een controller.
            // Als alles goed is ingevuld:
            sendToMainActivity()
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


    // Functie om een afbeelding te kiezen uit de galerij.
    // registerForActivityResult is een functie die een ActivityResultLauncher gebruikt.
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        // Controleer of de gebruiker een afbeelding heeft gekozen.
        if (result.resultCode == RESULT_OK) {
            // Verkrijg de URI van de geselecteerde afbeelding.
            val selectedImageUri = result.data?.data
            // Controleer of de URI niet null is.
            if (selectedImageUri != null) {
                // Laad de afbeelding in de ImageView met Glide
                Glide.with(this)
                    .load(selectedImageUri)
                    .into(ivProfilePicture)
            }
        }
    }

    // Functie om gebruikersgegevens op te halen.
    private fun fetchUserInfo(userId: String) {
        // TODO: Haal de gebruikersgegevens op uit de CustomerController
        //val user = UserController.getUserById(userId)
        //if (user != null) {
        //    etName.setText(user.fullName)
        //    etPhone.setText(user.phone)
        //    etEmail.setText(user.email)
        //    etWebsite.setText(user.website)
        //    etAddress.setText(user.street)
        //    etHouseNumber.setText(user.houseNumber)
        //    etPostalCode.setText(user.postalCode)
        //    etPlace.setText(user.place)
        //    etCountry.setText(user.country)
        //    etKVK.setText(user.kvkNumber)
        //    etIBAN.setText(user.iban)
        //    etBTW.setText(user.btw)
        //}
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

    private fun sendToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
}