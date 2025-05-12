package com.nmj_enterprise.crm_lite

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.ui.login.LoginChoiceActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Vertraging van 2 seconden voordat de gebruiker naar de MainActivity wordt gestuurd.
        Handler().postDelayed({
            // Stuur de gebruiker naar de MainActivity.
            val intent: Intent
            intent = Intent(this, LoginChoiceActivity::class.java)
            startActivity(intent)
        }, 2000)
    }
}