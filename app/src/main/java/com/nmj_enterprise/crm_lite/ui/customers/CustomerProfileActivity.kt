package com.nmj_enterprise.crm_lite.ui.customers

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.MotionEvent
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.R

class CustomerProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile)

        val notes = findViewById<EditText>(R.id.et_notesfield)
        notes.movementMethod = ScrollingMovementMethod()

        // Listener om te voorkomen dat de scroll van de EditText wordt geblokkeerd.
        notes.setOnTouchListener { v, event ->
            // Voorkom dan dat de parent view de touch event gebruikt.
            v.parent.requestDisallowInterceptTouchEvent(true)
            // Als de actie stopt, dan kan de parent weer de touch event gebruiken.
            if (event.action == MotionEvent.ACTION_UP) {
                v.parent.requestDisallowInterceptTouchEvent(false)
                v.performClick()
            }
            false
        }
    }
}