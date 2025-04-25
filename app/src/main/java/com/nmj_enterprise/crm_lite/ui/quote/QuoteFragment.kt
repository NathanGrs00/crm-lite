package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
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
    private var selectedQuote: Quote? = null
    private val quoteList = mutableListOf<Quote>()
    private lateinit var adapter: QuoteAdapter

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
        loadDummyQuotes()
    }

    private fun initViews() {
        binding.ivBackButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnQuoteCreate.setOnClickListener {
            val intent = Intent(requireContext(), QuoteCreateActivity::class.java)
            startActivity(intent)
        }

        binding.btnQuoteOpen.setOnClickListener {
            selectedQuote?.let { quote ->
                openPdf(quote.pdf_url)
            } ?: run {
                Toast.makeText(requireContext(), "Selecteer eerst een offerte", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadDummyQuotes() {
        val dummyQuotes = listOf(
            Quote(
                id = "1",
                userId = "user1",
                customerId = "customerA",
                template = "Standaard",
                createdDate = Timestamp(Date()),
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000))),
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
                createdDate = Timestamp(Date(System.currentTimeMillis() - (2 * 24 * 60 * 60 * 1000))),
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (14 * 24 * 60 * 60 * 1000))),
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
                expirationDate = Timestamp(Date(System.currentTimeMillis() + (3 * 24 * 60 * 60 * 1000))),
                products = listOf(
                    Product(name = "Package Z", price = 125.00),
                    Product(name = "Extra Option W", price = 25.00)
                ),
                subtotal = 150.00,
                total = 181.50,
                pdf_url = "https://example.com/quote3.pdf"
            )
        )

        // Bewaar de dummyQuotes in quoteList
        quoteList.clear()
        quoteList.addAll(dummyQuotes)

        // Maak de adapter met quoteList
        adapter = QuoteAdapter(requireContext(), quoteList) { quote ->
            selectedQuote = quote
        }
        binding.lvQuotes.adapter = adapter
    }
    private fun openPdf(pdfUrl: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf")
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Kan PDF niet openen", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}