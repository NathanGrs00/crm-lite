package com.nmj_enterprise.crm_lite.ui.quote

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.nmj_enterprise.crm_lite.databinding.FragmentQuoteCreateBinding

class QuoteCreateFragment : Fragment() {

    private var _binding: FragmentQuoteCreateBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Binding cannot be null")

    // Lijst met producten
    private val products = arrayOf(
        "Adviesgesprek 49,99",
        "Rapport 249,99",
        "Financiele audit 329,99"
    )
    private fun showProductsPopup() {
        AlertDialog.Builder(requireActivity())
            .setTitle("Selecteer producten")
            .setMultiChoiceItems(products, selectedProducts) { _, which, isChecked ->
                // Update de geselecteerde producten
                selectedProducts[which] = isChecked
            }
            .setPositiveButton("Bevestigen") { dialog, _ ->
                dialog.dismiss()
                showSelectedProducts()
            }
            .setNegativeButton("Annuleren") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .create()
            .apply {
                // Zorg dat de dialog groot genoeg is
                window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            .show()
    }

    // Om bij te houden welke producten geselecteerd zijn
    private val selectedProducts = BooleanArray(products.size)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuoteCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAddProducts.setOnClickListener {
            showProductsPopup()
        }
    }



    private fun showSelectedProducts() {
        val selectedItems = products.filterIndexed { index, _ ->
            selectedProducts[index]
        }

        if (selectedItems.isNotEmpty()) {
            val message = "Geselecteerde producten:\n" +
                    selectedItems.joinToString("\n")

            AlertDialog.Builder(requireContext())
                .setTitle("Uw selectie")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        } else {
            AlertDialog.Builder(requireContext())
                .setMessage("Geen producten geselecteerd")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}