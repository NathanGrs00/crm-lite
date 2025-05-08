package com.nmj_enterprise.crm_lite.ui.support

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.nmj_enterprise.crm_lite.databinding.FragmentSupportBinding

// Dit is de Supportpagina.
class SupportFragment : Fragment() {
    // binding is een object dat de views in de layout verbindt met de code
    private var _binding: FragmentSupportBinding? = null

    // binding get() is een functie die de waarde van _binding teruggeeft.
    // De reden dat we binding gebruiken is om te voorkomen dat we de _binding
    // meerdere keren moeten aanroepen en checken op null.
    private val binding get() = _binding!!

    // onCreateView is een functie die wordt aangeroepen wanneer de view van de fragment wordt gemaakt.
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Hier maken we de binding aan en geven we de layout door aan de binding.
        _binding = FragmentSupportBinding.inflate(inflater, container, false)

        // Terugknop functionaliteit
        val ivBack = binding.ivBackButton
        ivBack.setOnClickListener{
            findNavController().navigateUp()
        }

        // Hier geven we de root view van de binding terug.
        return binding.root
    }

    // Dit is nodig om de binding op te ruimen wanneer de view van de fragment wordt vernietigd.
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}