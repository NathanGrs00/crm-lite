package com.nmj_enterprise.crm_lite.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.ui.users.UserProfileActivity
import com.nmj_enterprise.crm_lite.databinding.FragmentHomeBinding
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.ui.login.LoginChoiceActivity

// Toont de homepagina van de app. In deze pagina kunnen gebruikers navigeren naar de verschillende
// pagina's van de app. De pagina bevat ook een profielknop die de gebruiker naar zijn profielpagina
// leidt.
class HomeFragment : Fragment() {

    // Dit is de binding voor de fragment_home.xml layout. De binding is een object dat de views in
    // de layout verbindt met de code. Dit is geinitialiseerd in onCreateView en vernietigd in
    // onDestroyView. Dit is gedaan om memory leaks te voorkomen.
    private var _binding: FragmentHomeBinding? = null

    // Dit is een niet-nullable referentie naar de binding. Dit wordt gebruikt om toegang te krijgen tot de
    // views in de layout. Het toegang krijgen tot de binding gebeurt via deze property om null pointer
    // exceptions te voorkomen.
    private val binding get() = _binding!!

    // Dit wordt uitgevoerd wanneer het fragment wordt gemaakt.
    // Inflate is een functie die de layout van het fragment laadt.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate de layout voor dit fragment met de binding class.
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        // Return de root view van de layout, omdat dit de view is die wordt weergegeven.
        return root
    }

    // Aangeroepen na het maken van de view. Dit is waar de UI-logica en listeners komen.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Referenties naar de knoppen in de xml file.
        val ivLogOut = binding.ivLogOut
        val ivProfileIcon = binding.ivProfileButton
        val ivProfilePicture = binding.ivProfilePicture

        // Krijg de gebruiker ID van de ingelogde gebruiker.
        val userId = FirebaseAuth.getInstance().uid!!

        // Haal de gebruiker op uit de database met behulp van de UserRepository.
        UserRepository().getUserById(userId) { result ->
            // Als de gebruiker succesvol is opgehaald,
            result.onSuccess { user ->
                // Als de gebruiker geen logoUrl heeft, gebruik dan een standaard afbeelding.
                if (user.logoUrl.isEmpty()) {
                    ivProfilePicture.setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.test_image_user,
                            null
                        )
                    )
                } else {
                    // Als de gebruiker een logoUrl heeft, zet de base64 om in een bitmap.
                    val bitmap = ImagePickerService().loadImageFromBase64(user.logoUrl)
                    // Als er een bitmap is, laad deze dan in de ImageView.
                    bitmap?.let {
                        // Gebruik Glide om de afbeelding in de ImageView te laden.
                        Glide.with(this).load(it).into(ivProfilePicture)
                    }
                }
            }
        }

        // Uitlogknop.
        ivLogOut.setOnClickListener{
            // Log de gebruiker uit en stuur ze naar de inlogpagina.
            FirebaseAuth.getInstance().signOut()
            val sendTo = Intent(context, LoginChoiceActivity::class.java)
            startActivity(sendTo)
        }

        // Roep de functie aan om te navigeren naar de profielpagina.
        ivProfileIcon.setOnClickListener{
            navigateToProfile()
        }
        ivProfilePicture.setOnClickListener{
            navigateToProfile()
        }

        // --- Navigatie knoppen ---
        // De knoppen in de layout zijn ingesteld om de gebruiker naar de verschillende pagina's
        // van de app te navigeren.
        // binding wordt gebruikt om toegang te krijgen tot de views in de layout.
        // Navigeren naar de klantenpagina.
        val btnCustomers: Button = binding.btnCustomers
        btnCustomers.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_customers
        }

        // Navigeren naar de offertespagina.
        val btnQuotes: Button = binding.btnQuotes
        btnQuotes.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_quote
        }

        // Navigeren naar de productenpagina.
        val btnProducts: Button = binding.btnProducts
        btnProducts.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_product
        }

        // Navigeren naar de supportpagina.
        val btnSupport: Button = binding.btnSupport
        btnSupport.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_support
        }
    }

    // Navigeren naar de profielpagina van de gebruiker.
    private fun navigateToProfile() {
        val sendTo = Intent(context, UserProfileActivity::class.java)
        startActivity(sendTo)
    }

    // Aanroepen voordat de view wordt vernietigd.
    // Dit is waar de binding wordt vernietigd om memory leaks te voorkomen.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}