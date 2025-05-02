package com.nmj_enterprise.crm_lite.ui.users

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.MainActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.UserController
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import kotlin.math.log
import com.nmj_enterprise.crm_lite.service.ImagePickerService

class UserMutateActivity : AppCompatActivity() {
    // UI elementen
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
    private lateinit var loadingDialog: LoadingScreenService

    private var editMode: Boolean = false
    private val imagePickerService = ImagePickerService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_mutate)
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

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

        // Verkrijg de intent en extra's
        val userId = intent.getStringExtra("userId")
        editMode = intent.getBooleanExtra("editMode", false)
        // Vul de velden in als we in de bewerkmodus zijn
        if (editMode && userId != null) {
            fetchUserInfo(userId)
        } else {
            loadingDialog.dismiss()
        }

        findViewById<TextView>(R.id.tv_changephoto).setOnClickListener {
            imagePickerService.pickImage(this)
        }

        // Instellen van de knoppen
        findViewById<ImageView>(R.id.iv_save_button).setOnClickListener { onSavePress() }
        findViewById<Button>(R.id.btn_save).setOnClickListener { onSavePress() }
        findViewById<ImageView>(R.id.iv_back_button).setOnClickListener { cancelScreen() }
        findViewById<Button>(R.id.btn_cancel).setOnClickListener { cancelScreen() }
    }

    // Bepalen of het een nieuwe gebruiker of een bestaande gebruiker is
    private fun onSavePress() {
        if (editMode) {
            saveExistingUser()
        } else {
            registerUser()
        }
    }

    // Nieuwe gebruiker registreren
    private fun registerUser() {
        val email = etEmail.text.toString()
        val password = etPassword.text.toString()

        val auth = FirebaseAuth.getInstance()

        // Maakt een nieuwe gebruiker aan met het e-mailadres en wachtwoord in FirebaseAuth
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                // Als de registratie is gelukt, haal de userId op. uid is de unieke ID van de gebruiker
                // ?: voert iets uit als de waarde null is, in dit geval return@addOnSuccessListener
                // Dit zorgt ervoor dat de code niet verder gaat als de userId null is
                val userId = authResult.user?.uid ?: return@addOnSuccessListener

                val logoUrl = ivProfilePicture.tag?.toString() ?: ""

                // Maak een nieuwe gebruiker aan met de gegevens uit de invoervelden
                val user = userController.createUserFromInput(
                    context = this,
                    editMode = editMode,
                    id = userId,
                    name = etName.text.toString(),
                    phone = etPhone.text.toString(),
                    email = email,
                    password = password,
                    website = etWebsite.text.toString(),
                    kvk = etKVK.text.toString(),
                    address = etAddress.text.toString(),
                    houseNumber = etHouseNumber.text.toString(),
                    postalCode = etPostalCode.text.toString(),
                    place = etPlace.text.toString(),
                    country = etCountry.text.toString(),
                    iban = etIBAN.text.toString(),
                    btw = etBTW.text.toString(),
                    logoUrl = logoUrl
                )

                // Sla de gebruiker op in de database
                if (user != null) {
                    UserRepository().addUser(user) { result ->
                        // Toon een succes- of foutmelding
                        result.onSuccess {
                            Toast.makeText(this, "Gebruiker succesvol opgeslagen", Toast.LENGTH_SHORT).show()
                            // Ga terug naar het hoofdscherm
                            val intent = Intent(this, MainActivity::class.java)
                            startActivity(intent)
                        }.onFailure {
                            Toast.makeText(this, "Opslaan mislukt: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Registratie gefaald: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Bestaande gebruiker opslaan
    private fun saveExistingUser() {
        // Verkrijg de userId van de intent
        val userId = intent.getStringExtra("userId") ?: return
        val logoUrl = ivProfilePicture.tag?.toString() ?: ""

        // Maak een nieuwe gebruiker aan met de gegevens uit de invoervelden
        val user = userController.createUserFromInput(
            context = this,
            editMode = editMode,
            id = userId,
            name = etName.text.toString(),
            phone = etPhone.text.toString(),
            email = etEmail.text.toString(),
            password = etPassword.text.toString(),
            website = etWebsite.text.toString(),
            kvk = etKVK.text.toString(),
            address = etAddress.text.toString(),
            houseNumber = etHouseNumber.text.toString(),
            postalCode = etPostalCode.text.toString(),
            place = etPlace.text.toString(),
            country = etCountry.text.toString(),
            iban = etIBAN.text.toString(),
            btw = etBTW.text.toString(),
            logoUrl = logoUrl
        )

        // Als de gebruiker niet null is, sla deze dan op in de database
        if (user != null) {
            UserRepository().updateUser(user) { result ->
                result.onSuccess {
                    Toast.makeText(this, "Gebruiker succesvol opgeslagen", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }.onFailure {
                    Toast.makeText(this, "Opslaan mislukt: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Haal de gebruikersinformatie op
    private fun fetchUserInfo(userId: String) {
        // Haal de gebruiker op uit de database
        UserRepository().getUserById(userId) { result ->
            // Als het ophalen van de gebruiker is gelukt, vul de invoervelden in
            result.onSuccess { user ->
                println(user)
                etName.setText(user.companyName)
                etPhone.setText(user.phone)
                etEmail.setText(user.email)
                etWebsite.setText(user.website)
                etPassword.setHint("Vul je wachtwoord opnieuw in")
                etAddress.setText(user.street)
                etHouseNumber.setText(user.houseNumber)
                etPostalCode.setText(user.postalCode)
                etPlace.setText(user.place)
                etCountry.setText(user.country)
                etKVK.setText(user.kvkNumber)
                etIBAN.setText(user.ibanNumber)
                etBTW.setText(user.btwNumber)

                if (user.logoUrl.isEmpty()) {
                    ivProfilePicture.setImageDrawable(
                        ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null)
                    )
                } else {
                    val bitmap = imagePickerService.loadImageFromBase64(user.logoUrl)
                    bitmap?.let {
                        Glide.with(this).load(it).into(ivProfilePicture)
                    }
                }
                loadingDialog.dismiss()
            }.onFailure {
                Toast.makeText(this, "Niet gelukt om gebruiker op te halen.", Toast.LENGTH_SHORT).show()
                loadingDialog.dismiss()
            }
        }
    }

    // Annuleer de wijzigingen en sluit het scherm
    private fun cancelScreen() {
        // Vraag de gebruiker of hij/zij zeker weet dat hij/zij de wijzigingen wil annuleren
        AlertDialog.Builder(this)
            .setMessage("Weet je zeker dat je de wijzigingen wilt annuleren?")
            .setCancelable(false)
            .setPositiveButton("Ja") { _, _ -> finish() }
            .setNegativeButton("Nee") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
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