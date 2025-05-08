package com.nmj_enterprise.crm_lite.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.MainActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.ui.users.UserListActivity

class LoginActivity: AppCompatActivity() {
    // Variabelen
    private var auth: FirebaseAuth = FirebaseAuth.getInstance()
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var ivBack: ImageView

    // onCreate() is de eerste functie die wordt aangeroepen wanneer de activiteit wordt gemaakt
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Stel de layout in voor deze activiteit
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        ivBack = findViewById(R.id.iv_back)

        // Login knop functionaliteit
        btnLogin.setOnClickListener {
            // Pak de ingevoerde waarden van de EditText velden
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Controleer of de velden leeg zijn
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                    "Vul een e-mailadres en wachtwoord in",
                    Toast.LENGTH_SHORT).show()
                // Stop de functie hier
                return@setOnClickListener
            } else {
                // Als de velden niet leeg zijn, probeer dan in te loggen
                signInUser(email, password)
            }
        }

        // Terug knop functionaliteit
        ivBack.setOnClickListener {
            finish()
        }
    }

    // onStart() wordt aangeroepen wanneer de activiteit zichtbaar wordt
    // Dit zit niet in de onCreate,
    // omdat je niet elke keer als de gebruiker terugkomt naar de activiteit, deze check wil doen.
    override fun onStart() {
        super.onStart()
        // Controleer of de gebruiker al is ingelogd
        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkAdmin(currentUser.uid)
        }
    }

    // Functie om de gebruiker in te loggen
    private fun signInUser(email: String, password: String) {
        // Gebruikt Firebase Authentication om de gebruiker in te loggen
        auth.signInWithEmailAndPassword(email, password)
            // Als de functie is uitgevoerd,
            .addOnCompleteListener(this) { task ->
                // Als de login succesvol is
                if (task.isSuccessful) {
                    // Haal de huidige gebruikerId op
                    val userId = auth.currentUser?.uid
                    // Als de gebruikerId niet null is, controleer dan of de gebruiker een admin is
                    if (userId != null) {
                        checkAdmin(userId)
                    }
                } else {
                    // Als de login mislukt, geef een foutmelding weer
                    Toast.makeText(
                        this,
                        "Login mislukt. ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // Functie om te controleren of de gebruiker een admin is
    private fun checkAdmin(userId: String) {
        // Maak een instantie van de UserRepository
        val userRepository = UserRepository()
        // Haal de gebruiker op met de opgegeven userId
        userRepository.getUserById(userId) { result ->
            // Als de gebruiker is opgehaald
            result.onSuccess { user ->
                // Controleer of de gebruiker een admin is
                if (user.isAdmin) {
                    // Als de gebruiker een admin is, ga naar de UserListActivity
                    val intent = Intent(this, UserListActivity::class.java)
                    startActivity(intent)
                } else {
                    // Als de gebruiker geen admin is, ga naar de MainActivity
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
                // Sluit de LoginActivity
                finish()
            }.onFailure { exception ->
                Toast.makeText(this, "Ophalen van de gebruiker mislukt: $exception", Toast.LENGTH_SHORT).show()
            }
        }
    }
}