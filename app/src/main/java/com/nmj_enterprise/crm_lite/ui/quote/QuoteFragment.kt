package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.databinding.FragmentQuoteBinding
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService

class QuoteFragment : Fragment() {

    private var _binding: FragmentQuoteBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding cannot be null")
    private var selectedQuote: Quote? = null
    private val quoteList = mutableListOf<Quote>()
    private lateinit var adapter: QuoteAdapter
    private lateinit var loadingDialog: LoadingScreenService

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
        loadingDialog = LoadingScreenService()
        loadingDialog.show(parentFragmentManager, "loading")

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
                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId == null) {
                    Toast.makeText(requireContext(), "Geen gebruiker gevonden", Toast.LENGTH_SHORT)
                        .show()
                    return@let
                }

                val userRepository = UserRepository()
                val customerController = CustomerController(requireContext())
                val productController = ProductController(requireContext())

                // Fetch the user
                userRepository.getUserById(userId) { userResult ->
                    userResult.onSuccess { user ->
                        // Fetch the customer
                        customerController.getCustomerById(quote.customerId) { customerResult ->
                            customerResult.onSuccess customerResult@ { customer ->
                                if (customer == null) {
                                    Toast.makeText(
                                        requireContext(),
                                        "Geen klant gevonden",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@customerResult
                                }

                                // Fetch products for the quote
                                val productIds = quote.productQuantities.keys.map { it.id }.toSet()
                                productController.getProductsByIds(productIds) { productResult ->
                                    productResult.onSuccess { products ->
                                        val productMap = products.associateBy { it.id }

                                        // Generate and send the quote
                                        val pdfController = PdfController()
                                        pdfController.generateAndSendQuote(
                                            requireContext(),
                                            customer,
                                            user,
                                            quote,
                                            productMap
                                        )
                                    }.onFailure { exception ->
                                        Toast.makeText(
                                            requireContext(),
                                            "Fout bij het ophalen van producten: ${exception.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }.onFailure { exception ->
                                Toast.makeText(
                                    requireContext(),
                                    "Fout bij het ophalen van de klant: ${exception.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }.onFailure { exception ->
                        Toast.makeText(
                            requireContext(),
                            "Fout bij het ophalen van de gebruiker: ${exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } ?: run {
                Toast.makeText(requireContext(), "Selecteer eerst een offerte", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun loadQuotes() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(requireContext(), "Geen gebruiker gevonden", Toast.LENGTH_SHORT).show()
            loadingDialog.dismiss()
            return
        }

        val quoteController = QuoteController()
        quoteController.getQuoteList(userId) { result ->
            result.onSuccess { quotes ->
                quoteList.clear()
                quoteList.addAll(quotes)
                adapter.notifyDataSetChanged()
                loadingDialog.dismiss()
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Fout bij het ophalen van offertes: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
                loadingDialog.dismiss()
            }
        }

        // Maak de adapter met quoteList
        adapter = QuoteAdapter(requireContext(), quoteList) { quote ->
            selectedQuote = quote
        }
        binding.lvQuotes.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}