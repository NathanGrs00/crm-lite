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
    private lateinit var auth: FirebaseAuth
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var ivBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        ivBack = findViewById(R.id.iv_back)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vul een e-mailadres en wachtwoord in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            } else {
                signInUser(email, password)
            }
        }

        ivBack.setOnClickListener {
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        // Controleer of de gebruiker al is ingelogd
        val currentUser = auth.currentUser
        if (currentUser != null) {
            checkAdmin(currentUser.uid)
        }
    }

    private fun signInUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    if (userId != null) {
                        checkAdmin(userId)
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Login mislukt. ${task.exception?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun checkAdmin(userId: String) {
        val userRepository = UserRepository()
        userRepository.getUserById(userId) { result ->
            result.onSuccess { user ->
                if (user.isAdmin) {
                    val intent = Intent(this, UserListActivity::class.java)
                    startActivity(intent)
                } else {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
                finish()
            }.onFailure { exception ->
                Toast.makeText(this, "Ophalen van de gebruiker mislukt: $exception", Toast.LENGTH_SHORT).show()
            }
        }
    }
}