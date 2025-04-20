package com.nmj_enterprise.crm_lite.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.nmj_enterprise.crm_lite.databinding.FragmentCustomersBinding
import com.nmj_enterprise.crm_lite.model.Customer

class CustomersFragment : Fragment() {

    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        val root: View = binding.root

        // Dummy data voor klanten
        val customers = listOf(
            Customer(
                id = "1",
                userId = "user1",
                fullName = "S. van Wiers",
                email = "s.vanwiers@example.com",
                phone = "0612345678",
                street = "Kerkstraat",
                houseNumber = "42",
                place = "Amsterdam",
                postalCode = "1012 AB",
                country = "Nederland",
                kvkNumber = "12345678",
                paymentMethod = "Creditcard",
                notes = "Belangrijke klant",
                logoUrl = "https://example.com/profiles/vanwiers.jpg"
            ),
            Customer(
                id = "2",
                userId = "user1",
                fullName = "D. van Dijk",
                email = "d.vandijk@example.com",
                phone = "0687654321",
                street = "Damstraat",
                houseNumber = "15",
                place = "Rotterdam",
                postalCode = "3011 AA",
                country = "Nederland",
                kvkNumber = "87654321",
                paymentMethod = "PayPal",
                notes = "Regelmatige klant",
                logoUrl = "https://example.com/profiles/vanwiers.jpg"
            )
        )

        // Stel de adapter in met de dummy data
        val adapter = CustomerListAdapter(requireContext(), customers)
        binding.lvCustomerList.adapter = adapter

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}