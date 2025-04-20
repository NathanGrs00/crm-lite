package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.databinding.FragmentQuoteBinding
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import java.util.Date

class QuoteFragment : Fragment() {

    private var _binding: FragmentQuoteBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding cannot be null")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        loadDummyQuotes() // Laad de dummy quotes
    }

    private fun initViews() {
        binding.ivBackButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnQuoteCreate.setOnClickListener {
            val intent = Intent(requireContext(), QuoteCreateActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadDummyQuotes() {
        // Maak een lijst van dummy Quote objecten
        val dummyQuotes = listOf(
            Quote(
                id = "1",
                userId = "user1",
                customerId = "customerA",
                template = "Standaard",
                createdDate = Timestamp(Date()),
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000))), // Over 7 dagen
                products = listOf(
                    Product(name = "Product X", price = 19.99),
                    Product(name = "Service Y", price = 49.50)
                ),
                subtotal = 69.49,
                total = 84.08,
                pdf_url = "https://example.com/quote1.pdf"
            ),
            Quote(
                id = "2",
                userId = "user2",
                customerId = "customerB",
                template = "Uitgebreid",
                createdDate = Timestamp(Date(System.currentTimeMillis() - (2 * 24 * 60 * 60 * 1000))), // 2 dagen geleden
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (14 * 24 * 60 * 60 * 1000))), // Over 14 dagen
                products = listOf(
                    Product(name = "Item A", price = 99.00)
                ),
                subtotal = 99.00,
                total = 119.79,
                pdf_url = "https://example.com/quote2.pdf"
            ),
            Quote(
                id = "3",
                userId = "user1",
                customerId = "customerC",
                template = "Basis",
                createdDate = Timestamp(Date()),
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000))), // Over 3 dagen
                products = listOf(
                    Product(name = "Package Z", price = 125.00),
                    Product(name = "Extra Option W", price = 25.00)
                ),
                subtotal = 150.00,
                total = 181.50,
                pdf_url = "https://example.com/quote3.pdf"
            )
            // Voeg hier meer dummy quotes toe indien nodig
        )

        // Maak een adapter voor de ListView met de dummy data
        val adapter = QuoteAdapter(requireContext(), dummyQuotes)
        binding.lvQuotes.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}