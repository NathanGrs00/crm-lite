package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Customer

class CustomerDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_details)

        // De pagina laden met de gegevens van de klant.
        // TODO: Vervang met de echte data van de klant
        val dummyCustomer = Customer("1",
            "2",
            "Henk Broers",
            "henk@hotmail.nl",
            "06-12345678",
            "Berkenlaan",
            "12",
            "Schiermonnikoog",
            "1234 AB",
            "Netherlands",
            "",
            "Overmaken",
            "26/03/25: Afspraak gemaakt",
            "")

        val tvCustomerName = findViewById<TextView>(R.id.tv_customername)
        tvCustomerName.text = dummyCustomer.fullName

        val tvCustomerEmail = findViewById<TextView>(R.id.tv_email)
        tvCustomerEmail.text = dummyCustomer.email

        val tvCustomerPhone = findViewById<TextView>(R.id.tv_phone)
        tvCustomerPhone.text = dummyCustomer.phone

        val tvCustomerStreet = findViewById<TextView>(R.id.tv_address)
        tvCustomerStreet.text = dummyCustomer.street

        val tvCustomerHouseNumber = findViewById<TextView>(R.id.tv_address_number)
        tvCustomerHouseNumber.text = dummyCustomer.houseNumber

        val tvCustomerPostal = findViewById<TextView>(R.id.tv_postalcode)
        tvCustomerPostal.text = dummyCustomer.postalCode

        val tvCustomerPlace = findViewById<TextView>(R.id.tv_place)
        tvCustomerPlace.text = dummyCustomer.place

        val tvCustomerCountry = findViewById<TextView>(R.id.tv_country)
        tvCustomerCountry.text = dummyCustomer.country

        // Verwijder de KVK layout als de klant geen KVK heeft.
        val tvCustomerKvk = findViewById<TextView>(R.id.tv_kvknumber)
        val llCustomerKvk = findViewById<LinearLayout>(R.id.ll_kvknumber)
        if (tvCustomerKvk.text == "KVK-nummer") {
            llCustomerKvk.visibility = LinearLayout.GONE
        } else {
            tvCustomerKvk.text = dummyCustomer.kvkNumber
        }

        val tvCustomerPayment = findViewById<TextView>(R.id.tv_paymentmethod)
        tvCustomerPayment.text = dummyCustomer.paymentMethod

        // Vervangt de placeholder met de echte afbeelding van de klant.
        val ivCustomerLogo = findViewById<ImageView>(R.id.iv_profile_picture)
        if (dummyCustomer.logoUrl.isNotEmpty()) {
            // Glide is een library voor het laden van afbeeldingen van een URL.
            Glide.with(this)
                .load(dummyCustomer.logoUrl)
                .placeholder(R.drawable.test_image_user)
                .error(R.drawable.test_image_user)
                .into(ivCustomerLogo)
        } else {
            ivCustomerLogo.setImageResource(R.drawable.test_image_user)
        }

        // Knoppen functionaliteit
        val btnEdit = findViewById<ImageView>(R.id.iv_edit_button)
        btnEdit.setOnClickListener{
            val intent = Intent(this, CustomerMutateActivity::class.java)
            intent.putExtra("editMode", true)
            intent.putExtra("customerId", dummyCustomer.id)
            startActivity(intent)
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }

}