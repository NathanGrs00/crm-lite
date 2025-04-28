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
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.controller.QuoteController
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
        loadQuotes()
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
                openPdf(quote.pdfUrl)
            } ?: run {
                Toast.makeText(requireContext(), "Selecteer eerst een offerte", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadQuotes() {
        //TODO: Vervang met userId.
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(requireContext(), "Geen gebruiker gevonden", Toast.LENGTH_SHORT).show()
            return
        }

        val quoteController = QuoteController()
        quoteController.getQuoteList(userId) { result ->
            result.onSuccess { quotes ->
                quoteList.clear()
                quoteList.addAll(quotes)
                adapter.notifyDataSetChanged()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Fout bij het ophalen van offertes: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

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

        val packageManager = requireContext().packageManager
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Geen PDF-viewer gevonden. Installeer er een om dit bestand te openen.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}