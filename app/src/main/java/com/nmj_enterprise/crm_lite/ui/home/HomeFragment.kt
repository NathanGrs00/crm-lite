package com.nmj_enterprise.crm_lite.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.ui.users.UserProfileActivity
import com.nmj_enterprise.crm_lite.databinding.FragmentHomeBinding

// Displays the home screen of the app. In this fragment, the user can navigate to different main
// pages of the app.
class HomeFragment : Fragment() {

    // This holds the reference of the binding, which is initialised in onCreateView and destroyed
    // in onDestroyView. This is done to avoid memory leaks.
    private var _binding: FragmentHomeBinding? = null

    // Non-nullable reference to the binding. This is used to access the views in the layout.
    // Accessing the binding is done through this property to avoid null pointer exceptions.
    private val binding get() = _binding!!

    // This method is called when the fragment is created. It inflates the layout and sets up the
    // views in the layout.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment.
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        // Return the root view of the layout, because this is the view that will be displayed.
        return root
    }

    // Called after the view is created. This is where UI logic and listeners go.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get references to the profile icon and profile picture.
        val ivProfileIcon = binding.ivProfileButton
        val ivProfilePicture = binding.ivProfilePicture

        // Set the profile picture.
        //TODO: Replace hardcoded image with user profile picture.
        ivProfilePicture.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null))

        // Call the function that navigates to the profile page when the user
        // clicks the icon or image.
        ivProfileIcon.setOnClickListener{
            navigateToProfile()
        }
        ivProfilePicture.setOnClickListener{
            navigateToProfile()
        }

        // --- Navigation buttons ---
        // Set up the buttons to navigate to different pages of the app.
        // binding is used to access the views in the layout.
        // Navigating to the customers page.
        val btnCustomers: Button = binding.btnCustomers
        btnCustomers.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_customers
        }

        // Navigating to the quotes page.
        val btnQuotes: Button = binding.btnQuotes
        btnQuotes.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_quote
        }

        // Navigating to the products page.
        val btnProducts: Button = binding.btnProducts
        btnProducts.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_product
        }

        // Navigating to the support page.
        val btnSupport: Button = binding.btnSupport
        btnSupport.setOnClickListener{
            requireActivity().findViewById<BottomNavigationView>(R.id.nav_view).selectedItemId = R.id.navigation_support
        }
    }

    // Function to navigate to the profile page.
    private fun navigateToProfile() {
        val sendTo = Intent(context, UserProfileActivity::class.java)
        startActivity(sendTo)
        //TODO: Navigate to user profile.
    }

    // Called before view is destroyed, cleaning the binding reference to avoid memory leaks.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}