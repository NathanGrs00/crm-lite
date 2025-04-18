package com.nmj_enterprise.crm_lite.ui.users

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.UserController
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.repository.UserRepository

class UserMutateActivity : AppCompatActivity() {
    // UI elementen declareren
    private lateinit var ivProfilePicture: ImageView
    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etWebsite: EditText
    private lateinit var etKVK: EditText
    private lateinit var etAddress: EditText
    private lateinit var etHouseNumber: EditText
    private lateinit var etPostalCode: EditText
    private lateinit var etPlace: EditText
    private lateinit var etCountry: EditText
    private lateinit var etIBAN: EditText
    private lateinit var etBTW: EditText
    private lateinit var userController: UserController

    private var editMode: Boolean = false

    // TODO: Wijzig de URL naar een echte afbeelding
    private val DUMMY_IMAGE_URL = "https://example.com/dummy-profile-picture.jpg"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_mutate)

        // Initialiseer de UI elementen
        ivProfilePicture = findViewById(R.id.iv_profile_picture)
        etName = findViewById(R.id.et_user_name)
        etPhone = findViewById(R.id.et_user_phone)
        etEmail = findViewById(R.id.et_user_email)
        etPassword = findViewById(R.id.et_password)
        etWebsite = findViewById(R.id.et_user_website)
        etKVK = findViewById(R.id.et_user_kvk)
        etAddress = findViewById(R.id.et_user_address)
        etHouseNumber = findViewById(R.id.et_user_house_number)
        etPostalCode = findViewById(R.id.et_user_postalcode)
        etPlace = findViewById(R.id.et_user_place)
        etCountry = findViewById(R.id.et_user_country)
        etIBAN = findViewById(R.id.et_user_iban)
        etBTW = findViewById(R.id.et_user_btw)
        userController = UserController()

        // Controleer of we in de bewerkmodus zitten
        val userId = intent.getStringExtra("userId")
        editMode = intent.getBooleanExtra("editMode", false)
        if (editMode && userId != null) {
            fetchUserInfo(userId)
        }

        // Initialiseer de knoppen
        val tvChangePhoto = findViewById<TextView>(R.id.tv_changephoto)
        tvChangePhoto.setOnClickListener {
            //TODO: Verander deze functie om een echte afbeelding te kiezen
            Toast.makeText(this, "Functie ontbreekt nog", Toast.LENGTH_SHORT).show()
        }

        val ivSaveButton = findViewById<ImageView>(R.id.iv_save_button)
        val btnSave = findViewById<Button>(R.id.btn_save)
        ivSaveButton.setOnClickListener { onSavePress() }
        btnSave.setOnClickListener { onSavePress() }

        val ivCancelButton = findViewById<ImageView>(R.id.iv_back_button)
        val btnBack = findViewById<Button>(R.id.btn_cancel)
        ivCancelButton.setOnClickListener { cancelScreen() }
        btnBack.setOnClickListener { cancelScreen() }

        // Laad de afbeelding in de ImageView
        Glide.with(this).load(DUMMY_IMAGE_URL).into(ivProfilePicture)
    }

    // Functie om te kiezen of de gebruiker een nieuwe gebruiker wil registreren of een bestaande gebruiker wil bewerken
    private fun onSavePress() {
        if (editMode) {
            saveExistingUser()
        } else {
            registerUser()
        }
    }

    // Functie om de gebruiker op te slaan
    private fun handleUserSave(onUserReady: (String) -> User) {
        // TODO: Vervang deze functie door een echte afbeelding uploadfunctie
        val user = onUserReady(DUMMY_IMAGE_URL)
        val userRepository = UserRepository()
        // Sla de gebruiker op in de database
        userRepository.addUser(user) { result ->
            // Controleer of het opslaan is gelukt
            result.onSuccess {
                Toast.makeText(this, "Gebruiker succesvol opgeslagen", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(this, "Opslaan mislukt: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Functie om een nieuwe gebruiker te registreren
    private fun registerUser() {
        val email = etEmail.text.toString()
        val password = etPassword.text.toString()

        // Controleer of de ingevoerde gegevens niet geldig zijn
        if (!userController.checkUserInput(
                this,
                etName.text.toString(),
                etPhone.text.toString(),
                email,
                etWebsite.text.toString(),
                etKVK.text.toString(),
                etAddress.text.toString(),
                etHouseNumber.text.toString(),
                etPostalCode.text.toString(),
                etPlace.text.toString(),
                etCountry.text.toString(),
                etIBAN.text.toString(),
                etBTW.text.toString()
            )
        ) {
            // Anders de functie verlaten
            return
        }

        // Initialiseer Firebase Auth
        val auth = FirebaseAuth.getInstance()

        // Maak een nieuwe gebruiker aan met het opgegeven e-mailadres en wachtwoord
        auth.createUserWithEmailAndPassword(email, password)
            // Als het aanmaken van de gebruiker is gelukt
            .addOnSuccessListener { authResult ->
                // Haal de gebruiker op voor de id
                val firebaseUser = authResult.user
                if (firebaseUser != null) {
                    // Sla de gebruiker op in de database
                    handleUserSave { imageUrl ->
                        User(
                            id = firebaseUser.uid,
                            adminId = "1",
                            companyName = etName.text.toString(),
                            email = email,
                            password = password,
                            phone = etPhone.text.toString(),
                            website = etWebsite.text.toString(),
                            street = etAddress.text.toString(),
                            houseNumber = etHouseNumber.text.toString(),
                            postalCode = etPostalCode.text.toString(),
                            place = etPlace.text.toString(),
                            country = etCountry.text.toString(),
                            kvkNumber = etKVK.text.toString(),
                            btwNumber = etBTW.text.toString(),
                            ibanNumber = etIBAN.text.toString(),
                            licenseKey = "Standaardlicentie",
                            logoUrl = imageUrl
                        )
                    }
                }
            }
            // Als het aanmaken van de gebruiker is mislukt, geef een foutmelding weer
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Registratie gefaald: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Functie om een bestaande gebruiker op te slaan
    private fun saveExistingUser() {
        // Sla de gebruiker op in de database
        handleUserSave { imageUrl ->
            User(
                // is is meegegeven tijdens selecteren van de gebruiker
                id = intent.getStringExtra("userId") ?: "",
                adminId = "1",
                companyName = etName.text.toString(),
                email = etEmail.text.toString(),
                password = etPassword.text.toString(),
                phone = etPhone.text.toString(),
                website = etWebsite.text.toString(),
                street = etAddress.text.toString(),
                houseNumber = etHouseNumber.text.toString(),
                postalCode = etPostalCode.text.toString(),
                place = etPlace.text.toString(),
                country = etCountry.text.toString(),
                kvkNumber = etKVK.text.toString(),
                btwNumber = etBTW.text.toString(),
                ibanNumber = etIBAN.text.toString(),
                licenseKey = "Standaardlicentie",
                logoUrl = imageUrl
            )
        }
    }

    // Functie om de gebruikersinformatie op te halen
    private fun fetchUserInfo(userId: String) {
        val userRepository = UserRepository()
        // Haal de gebruiker op uit de database
        userRepository.getUserById(userId) { result ->
            result.onSuccess { user ->
                // Vul de invoervelden met de gebruikersinformatie
                etName.setText(user.companyName)
                etPhone.setText(user.phone)
                etEmail.setText(user.email)
                etWebsite.setText(user.website)
                etAddress.setText(user.street)
                etHouseNumber.setText(user.houseNumber)
                etPostalCode.setText(user.postalCode)
                etPlace.setText(user.place)
                etCountry.setText(user.country)
                etKVK.setText(user.kvkNumber)
                etIBAN.setText(user.ibanNumber)
                etBTW.setText(user.btwNumber)

                Glide.with(this).load(user.logoUrl).into(ivProfilePicture)
            }.onFailure {
                Toast.makeText(this, "Niet gelukt om gebruiker op te halen.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Functie om het scherm te annuleren
    private fun cancelScreen() {
        // Maak een bevestigingsdialoog
        val builder = AlertDialog.Builder(this)
        builder.setMessage("Weet je zeker dat je de wijzigingen wilt annuleren?")
            .setCancelable(false)
            .setPositiveButton("Ja") { _, _ -> finish() }
            .setNegativeButton("Nee") { dialog, _ -> dialog.dismiss() }
        val alert = builder.create()
        alert.show()
    }
}