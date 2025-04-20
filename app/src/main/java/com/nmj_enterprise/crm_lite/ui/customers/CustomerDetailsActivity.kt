package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController

class CustomerDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_details)

        val customerController = CustomerController()
        val customerId = intent.getStringExtra("customerId") ?: ""
        val customerResult = customerController.getCustomerById(customerId)
        val customer = customerResult.getOrNull()

        val tvKvkNumber = findViewById<TextView>(R.id.tv_kvknumber)
        val ivCustomerLogo = findViewById<ImageView>(R.id.iv_profile_picture)

        if (customer != null) {
            // De pagina laden met de gegevens van de klant.
            findViewById<TextView>(R.id.tv_customername).text = customer.fullName
            findViewById<TextView>(R.id.tv_email).text = customer.email
            findViewById<TextView>(R.id.tv_phone).text = customer.phone
            findViewById<TextView>(R.id.tv_address).text = customer.street
            findViewById<TextView>(R.id.tv_address_number).text = customer.houseNumber
            findViewById<TextView>(R.id.tv_postalcode).text = customer.postalCode
            findViewById<TextView>(R.id.tv_place).text = customer.place
            findViewById<TextView>(R.id.tv_country).text = customer.country
            tvKvkNumber.text = customer.kvkNumber
            findViewById<TextView>(R.id.tv_paymentmethod).text = customer.paymentMethod

            // Vervangt de placeholder met de echte afbeelding van de klant.
            if (customer.logoUrl.isNotEmpty()) {
                // Glide is een library voor het laden van afbeeldingen van een URL.
                Glide.with(this)
                    .load(customer.logoUrl)
                    .placeholder(R.drawable.test_image_user)
                    .error(R.drawable.test_image_user)
                    .into(ivCustomerLogo)
            }
        }

        // Verwijder de KVK layout als de klant geen KVK heeft.
        val llCustomerKvk = findViewById<LinearLayout>(R.id.ll_kvknumber)
        if (tvKvkNumber.text == "KVK-nummer") {
            llCustomerKvk.visibility = LinearLayout.GONE
        }

        ivCustomerLogo.setImageResource(R.drawable.test_image_user)


        // Knoppen functionaliteit
        val btnEdit = findViewById<ImageView>(R.id.iv_edit_button)
        btnEdit.setOnClickListener{
            val intent = Intent(this, CustomerMutateActivity::class.java)
            intent.putExtra("editMode", true)
            if (customer != null) {
                intent.putExtra("customerId", customer.id)
            }
            startActivity(intent)
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }

}