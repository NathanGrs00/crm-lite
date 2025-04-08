package com.nmj_enterprise.crm_lite

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Delaying for 2 seconds before starting the MainActivity
        Handler().postDelayed({
            // Sending the user to the MainActivity, via an Intent
            val intent: Intent
            intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }, 2000)
    }
}