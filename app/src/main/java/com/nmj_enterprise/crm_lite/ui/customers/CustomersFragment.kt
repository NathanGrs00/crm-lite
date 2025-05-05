package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.controller.CustomerController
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

        binding.btnSelectCustomer.setOnClickListener {
            val selectedCustomer = adapter.getSelectedCustomer()
            if (selectedCustomer != null) {
                val intent = Intent(requireContext(), CustomerProfileActivity::class.java)
                intent.putExtra("customerId", selectedCustomer.id)
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "Selecteer een klant", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnAddCustomer.setOnClickListener {
            val intent = Intent(requireContext(), CustomerMutateActivity::class.java)
            startActivity(intent)
        }

        val userId = FirebaseAuth.getInstance().uid ?: // Als er geen gebruiker is ingelogd, stop de uitvoering
            return

        val customerController = CustomerController(requireContext())
        customerController.getCustomerList(userId) { result ->
            if (result.isSuccess) {
                val customerList = result.getOrNull()
                if (customerList != null) {
                    originalCustomers.clear()
                    originalCustomers.addAll(customerList)
                    displayedCustomers.clear()
                    displayedCustomers.addAll(originalCustomers)
                    adapter.notifyDataSetChanged()
                    loadingDialog.dismiss()
                }
            } else {
                // Foutafhandeling
                Toast.makeText(requireContext(),
                    "Lijst met klanten kan niet worden opgehaald.",
                    Toast.LENGTH_SHORT).show()
                loadingDialog.dismiss()
            }
        }

        // Lijst met namen tonen in de listview
        adapter = CustomerListAdapter(requireContext(), displayedCustomers) { selectedCustomer ->
            if (selectedCustomer != null) {
                Toast.makeText(requireContext(), "Klant geselecteerd: ${selectedCustomer.fullName}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Geen klant geselecteerd", Toast.LENGTH_SHORT).show()
            }
        }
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