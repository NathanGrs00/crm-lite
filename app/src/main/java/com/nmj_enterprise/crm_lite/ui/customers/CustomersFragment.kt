package com.nmj_enterprise.crm_lite.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import com.nmj_enterprise.crm_lite.databinding.FragmentCustomersBinding
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import java.util.Locale

class CustomersFragment : Fragment() {

    private var _binding: FragmentCustomersBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CustomerListAdapter
    private val originalCustomers = mutableListOf<Customer>()
    private val displayedCustomers = mutableListOf<Customer>()
    private var isSearchVisible = false
    private lateinit var loadingDialog: LoadingScreenService

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View {
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingDialog = LoadingScreenService()
        loadingDialog.show(parentFragmentManager, "loading")
        //TODO: add dismiss after db operation.

        // Dummy data initialisatie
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

        originalCustomers.clear()
        originalCustomers.addAll(customers)
        displayedCustomers.clear()
        displayedCustomers.addAll(originalCustomers)

        // Lijst met namen tonen in de listview
        adapter = CustomerListAdapter(requireContext(), displayedCustomers)
        binding.lvCustomerList.adapter = adapter

        setupUiListeners()
    }

    private fun setupUiListeners() {
        // Terugknop functionaliteit
        binding.ivBackButton.setOnClickListener {
            if (isSearchVisible) {
                resetSearchState()
            } else {
                requireActivity().supportFragmentManager.popBackStack()
            }

        }

        // Zoekknop functionaliteit
        binding.ivSearchButton.setOnClickListener {
            showSearchView()
        }

        // zoekbalk functionaliteit
        binding.svSearchButton.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterCustomers(newText)
                return true
            }
        })

        binding.svSearchButton.setOnCloseListener {
            resetSearchState()
            true
        }
    }

    // Maak zoekbalk zichtbaar en focus erop
    private fun showSearchView() {
        binding.svSearchButton.visibility = View.VISIBLE
        binding.svSearchButton.requestFocus()
        isSearchVisible = true
    }

    // verberg zoekveld
    private fun resetSearchState() {
        binding.svSearchButton.setQuery("", false)
        binding.svSearchButton.visibility = View.GONE
        binding.tvCustomers.visibility = View.VISIBLE
        binding.svSearchButton.clearFocus()
        isSearchVisible = false

        // Reset naar originele lijst
        displayedCustomers.clear()
        displayedCustomers.addAll(originalCustomers)
        adapter.notifyDataSetChanged()
    }

    private fun filterCustomers(query: String?) {
        // filter op namen op te zoeken
        val searchQuery = query?.trim() ?: ""

        displayedCustomers.clear()
        displayedCustomers.addAll(
            if (searchQuery.isEmpty()) {
                originalCustomers
            } else {
                val lowerCaseQuery = searchQuery.lowercase(Locale.ROOT)
                originalCustomers.filter { customer ->
                    customer.fullName.contains(lowerCaseQuery, ignoreCase = true)
                }
            }
        )
        adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}