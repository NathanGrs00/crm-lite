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
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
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
        // inflater is nodig om de xml layout te kunnen omzetten naar een View
        inflater: LayoutInflater,
        // container is de ViewGroup waarin de fragment wordt geplaatst
        container: ViewGroup?,
        // savedInstanceState is een Bundle die de status van de fragment bevat
        savedInstanceState: Bundle?
    ): View {
        // Neemt de xml layout en zet deze om naar een View
        // Dit zorgt ervoor dat je de layout kan gebruiken in de fragment
        // zonder elke keer findViewById te hoeven gebruiken
        _binding = FragmentCustomersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Laadscherm tonen, parentFragmentManager in plaats van supportFragmentManager
        // omdat we in een fragment zijn
        loadingDialog = LoadingScreenService()
        loadingDialog.show(parentFragmentManager, "loading")

        // Open een klantenprofiel nadat de knop is ingedrukt
        binding.btnSelectCustomer.setOnClickListener {
            // Haal de geselecteerde klant op uit de adapter
            val selectedCustomer = adapter.getSelectedCustomer()
            // Als er een klant is geselecteerd, open het klantenprofiel
            if (selectedCustomer != null) {
                val intent = Intent(requireContext(), CustomerProfileActivity::class.java)
                // Stuur de klant ID mee naar de CustomerProfileActivity
                intent.putExtra("customerId", selectedCustomer.id)
                startActivity(intent)
            } else {
                // Als er geen klant is geselecteerd, geef een foutmelding weer
                ToastMakerUtils.showShortToast(requireContext(), "Selecteer een klant")
            }
        }

        // Nieuwe klant toevoegen knop
        binding.btnAddCustomer.setOnClickListener {
            // Stuur de gebruiker naar de CustomerMutateActivity, zonder een klant ID
            val intent = Intent(requireContext(), CustomerMutateActivity::class.java)
            startActivity(intent)
        }

        // Haal de huidige gebruiker op
        val userId = FirebaseAuth.getInstance().uid!!

        // Dynamisch de lijst met klanten ophalen
        val customerController = CustomerController(requireContext())
        // haal de lijst met klanten op
        customerController.getCustomerList(userId) { result ->
            // Als de lijst met klanten is opgehaald
            result.onSuccess{
                // getOrNull geeft de waarde of null terug
                val customerList = result.getOrNull()
                // Als de lijst met klanten niet null is
                if (customerList != null) {
                    originalCustomers.clear()
                    originalCustomers.addAll(customerList)
                    displayedCustomers.clear()
                    displayedCustomers.addAll(originalCustomers)
                    // Zet de adapter voor de listview
                    adapter.notifyDataSetChanged()
                    loadingDialog.dismiss()
                }
            }.onFailure {
                // Foutafhandeling
                ToastMakerUtils.showShortToast(requireContext(),
                    "Lijst met klanten kan niet worden opgehaald.")
                loadingDialog.dismiss()
            }
        }

        // Lijst met namen tonen in de listview
        // Zet de adapter voor de listview
        adapter = CustomerListAdapter(requireContext(), displayedCustomers) {}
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

    // Wanneer de fragment wordt vernietigd, maak de binding null
    // dit voorkomt memoryleaks
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}