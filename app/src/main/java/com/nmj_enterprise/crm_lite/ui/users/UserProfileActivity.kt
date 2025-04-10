package com.nmj_enterprise.crm_lite.ui.users

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User

class UserProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        // De pagina laden met de gegevens van de gebruiker.
        // TODO: Vervang met de echte data van de gebruiker
        val dummyUser = User("1",
            "2",
            "Bart van Baars",
            "bart@baarsfinance.nl",
            "test123",
            "06-12345678",
            "www.vanbaarsfinance.nl",
            "Hoofdstraat",
            "1",
            "Amsterdam",
            "1234 AB",
            "Nederland",
            "12345678",
            "NL123456789B01",
            "NL12BANK0123456789",
            "Standaard",
            "https://example.com/logo.png")
        val tvUserName = findViewById<TextView>(R.id.tv_username)
        tvUserName.text = dummyUser.companyName

        val tvUserEmail = findViewById<TextView>(R.id.tv_email)
        tvUserEmail.text = dummyUser.email

        val tvUserPhone = findViewById<TextView>(R.id.tv_phone)
        tvUserPhone.text = dummyUser.phone

        val tvUserWebsite = findViewById<TextView>(R.id.tv_website)
        tvUserWebsite.text = dummyUser.website

        val tvUserStreet = findViewById<TextView>(R.id.tv_address)
        tvUserStreet.text = dummyUser.street

        val tvUserHouseNumber = findViewById<TextView>(R.id.tv_user_housenumber)
        tvUserHouseNumber.text = dummyUser.houseNumber

        val tvUserPostal = findViewById<TextView>(R.id.tv_postalcode)
        tvUserPostal.text = dummyUser.postalCode

        val tvUserPlace = findViewById<TextView>(R.id.tv_place)
        tvUserPlace.text = dummyUser.place

        val tvUserCountry = findViewById<TextView>(R.id.tv_country)
        tvUserCountry.text = dummyUser.country

        val tvUserKvk = findViewById<TextView>(R.id.tv_kvknumber)
        tvUserKvk.text = dummyUser.kvkNumber

        val tvUserBtw = findViewById<TextView>(R.id.tv_btwnumber)
        tvUserBtw.text = dummyUser.btwNumber

        val tvUserIban = findViewById<TextView>(R.id.tv_ibannumber)
        tvUserIban.text = dummyUser.ibanNumber

        val ivUserLogo = findViewById<ImageView>(R.id.iv_profile_picture)
        ivUserLogo.setImageDrawable(ResourcesCompat.getDrawable(resources,
            R.drawable.test_image_user, null))

        val tvUserLicense = findViewById<TextView>(R.id.tv_license)
        tvUserLicense.text = dummyUser.licenseKey

        // Knop functionaliteit
        val btnEdit = findViewById<ImageView>(R.id.iv_edit_button)
        btnEdit.setOnClickListener{
            //TODO: Verzend naar de pagina om de gebruiker te bewerken
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }
}