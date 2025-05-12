package com.nmj_enterprise.crm_lite.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.service.PrivacyService
import com.nmj_enterprise.crm_lite.ui.users.UserMutateActivity

// Na de splashscreen kan de gebruiker kiezen om in te loggen of zich te registreren.
class LoginChoiceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_choice)

        val btnLogin = findViewById<Button>(R.id.btn_login)
        val btnRegister = findViewById<Button>(R.id.btn_register)

        btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        btnRegister.setOnClickListener {
            // Vraag de gebruiker om het privacybeleid te accepteren
            val privacyService = PrivacyService(this)
            privacyService.showPrivacyConfirmation {
                // Ga naar UserMutateActivity om een nieuwe gebruiker te registreren
                val intent = Intent(this, UserMutateActivity::class.java)
                // Zorg dat het een leeg formulier is.
                intent.putExtra("editMode", false)
                startActivity(intent)
            }
        }
    }
}