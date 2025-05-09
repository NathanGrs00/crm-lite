package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.databinding.FragmentQuoteBinding
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

class QuoteFragment : Fragment() {

    private var toast = ToastMakerUtils
    private var _binding: FragmentQuoteBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding cannot be null")
    private var selectedQuote: Quote? = null
    private val quoteList = mutableListOf<Quote>()
    private lateinit var adapter: QuoteAdapter
    private lateinit var loadingDialog: LoadingScreenService

    // by lazy voor de controllers en repository, om ze pas te initialiseren als ze nodig zijn
    // Het verschil met lateinit is dat je bij by lazy geen nullability hoeft te gebruiken
    // Deze hoeven ook niet geinitialiseerd te worden, om een null pointer exception te voorkomen
    private val userRepository by lazy { UserRepository() }
    private val customerController by lazy { CustomerController(requireContext()) }
    private val productController by lazy { ProductController(requireContext()) }
    private val pdfController by lazy { PdfController() }
    private val quoteController by lazy { QuoteController() }

    // userId is nullable omdat het kan zijn dat de gebruiker niet ingelogd is
    private var userId: String? = null

    // onCreateView wordt aangeroepen als de view van de fragment wordt aangemaakt
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Wanneer de view is aangemaakt, wordt onViewCreated aangeroepen
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Initialiseer het laadscherm
        loadingDialog = LoadingScreenService()
        loadingDialog.show(parentFragmentManager, "loading")

        // Haal de userId op van de ingelogde gebruiker
        userId = FirebaseAuth.getInstance().currentUser?.uid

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
            // Controleer of de gebruiker is ingelogd en of er een offerte is geselecteerd
            if (!validateInputs(userId)) {
                return@setOnClickListener
            }
            fetchUser(selectedQuote!!, userId!!)
        }
    }

    // functie om de gebruiker op te halen
    private fun fetchUser(quote: Quote, userId: String) {
        // Haal de gebruiker op
        userRepository.getUserById(userId) { userResult ->
            userResult.onSuccess { user ->
                // Haal de klant op
                fetchCustomer(quote, user)
            }.onFailure { exception ->
                toast.showShortToast(requireContext(),
                    "Fout bij het ophalen van de gebruiker: ${exception.message}")
            }
        }
    }

    // functie om de klant op te halen
    private fun fetchCustomer(quote: Quote, user: User) {
        customerController.getCustomerById(quote.customerId) { customerResult ->
            customerResult.onSuccess{ customer ->
                // Als de klant null is, geef een foutmelding
                if (customer == null) {
                    toast.showShortToast(requireContext(),"Geen klant gevonden")
                    return@onSuccess
                }
                // Haal de producten op
                fetchProducts(quote, user, customer)
            }.onFailure { exception ->
                toast.showShortToast(requireContext(),
                    "Fout bij het ophalen van de klant: ${exception.message}")
            }
        }
    }

    // functie om de producten op te halen
    private fun fetchProducts(quote: Quote, user: User, customer: Customer) {
        // productIds is een set van de productId's van de producten in de offerte
        val productIds = quote.productQuantities.keys
        // Gebruik de set om de producten op te halen
        productController.getProductsByIds(productIds) { productResult ->
            productResult.onSuccess { products ->
                // Voor alle producten, maak een map van de productId naar het product
                val productMap = products.associateBy { it.id }

                // Gebruik de klant, gebruiker en producten om de offerte te genereren
                pdfController.generateAndSendQuote(
                    requireContext(),
                    customer,
                    user,
                    quote,
                    productMap
                )
            }.onFailure { exception ->
                toast.showShortToast(requireContext(),
                    "Fout bij het ophalen van producten: ${exception.message}")
            }
        }
    }

    // functie om de offertes op te halen
    private fun loadQuotes() {
        // Als de userId null is, geef een foutmelding
        if (userId == null) {
            toast.showShortToast(requireContext(),"Geen gebruiker gevonden")
            loadingDialog.dismiss()
            return
        }

        // Haal de offertes op van de gebruiker
        quoteController.getQuoteList(userId!!) { result ->
            result.onSuccess { quotes ->
                // Voeg de offertes toe aan de lijst
                quoteList.clear()
                quoteList.addAll(quotes)
                adapter.notifyDataSetChanged()
                loadingDialog.dismiss()
            }.onFailure { exception ->
                toast.showShortToast(requireContext(),
                    "Fout bij het ophalen van offertes: ${exception.message}")
                loadingDialog.dismiss()
            }
        }

        // Maak de adapter met quoteList
        adapter = QuoteAdapter(requireContext(), quoteList) { quote ->
            selectedQuote = quote
        }
        binding.lvQuotes.adapter = adapter
    }

    // functie om de invoer te valideren
    private fun validateInputs(userId: String?): Boolean {
        if (selectedQuote == null) {
            toast.showShortToast(requireContext(),"Selecteer eerst een offerte")
            return false
        }
        if (userId == null) {
            toast.showShortToast(requireContext(),"Geen gebruiker gevonden")
            return false
        }
        return true
    }

    // functie om de view te vernietigen
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}