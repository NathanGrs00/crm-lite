package com.nmj_enterprise.crm_lite.ui.users

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

class UserProfileActivity : AppCompatActivity() {
    private lateinit var loadingDialog: LoadingScreenService
    private val imagePickerService = ImagePickerService()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

        setContentView(R.layout.activity_user_profile)
        val ivUserLogo = findViewById<ImageView>(R.id.iv_profile_picture)
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            // Als er geen userId is, ga terug naar de vorige pagina
            onBackPressedDispatcher.onBackPressed()
            finish()
            return
        }

        val userRepository = UserRepository()
        userRepository.getUserById(userId) { result ->
            result.onSuccess { user ->
                // De pagina laden met de gegevens van de gebruiker.
                findViewById<TextView>(R.id.tv_username).text = user.companyName
                findViewById<TextView>(R.id.tv_email).text = user.email
                findViewById<TextView>(R.id.tv_phone).text = user.phone
                findViewById<TextView>(R.id.tv_website).text = user.website
                findViewById<TextView>(R.id.tv_address).text = user.street
                findViewById<TextView>(R.id.tv_user_housenumber).text = user.houseNumber
                findViewById<TextView>(R.id.tv_postalcode).text = user.postalCode
                findViewById<TextView>(R.id.tv_place).text = user.place
                findViewById<TextView>(R.id.tv_country).text = user.country
                findViewById<TextView>(R.id.tv_kvknumber).text = user.kvkNumber
                findViewById<TextView>(R.id.tv_btwnumber).text = user.btwNumber
                findViewById<TextView>(R.id.tv_ibannumber).text = user.ibanNumber
                findViewById<TextView>(R.id.tv_license).text = user.licenseKey
                if (user.logoUrl.isEmpty()) {
                    ivUserLogo.setImageDrawable(ResourcesCompat.getDrawable(resources,
                        R.drawable.test_image_user, null))
                } else {
                    val bitmap = imagePickerService.loadImageFromBase64(user.logoUrl)
                    bitmap?.let {
                        Glide.with(this).load(it).into(ivUserLogo)
                    }
                }
                loadingDialog.dismiss()
            }.onFailure { exception ->
                ToastMakerUtils.showShortToast(this,
                    "Er is een fout opgetreden bij het ophalen van de gebruiker: ${exception.message}")
                loadingDialog.dismiss()
            }
        }

        // Knop functionaliteit
        val btnEdit = findViewById<ImageView>(R.id.iv_edit_button)
        btnEdit.setOnClickListener{
            val intent = Intent(this, UserMutateActivity::class.java)
            intent.putExtra("userId", userId)
            intent.putExtra("editMode", true)
            startActivity(intent)
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }
}