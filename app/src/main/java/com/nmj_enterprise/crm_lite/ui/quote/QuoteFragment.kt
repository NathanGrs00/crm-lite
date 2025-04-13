package com.nmj_enterprise.crm_lite.ui.quote

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.databinding.FragmentQuoteBinding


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
        setupObservers()

    }



    private fun initViews() {
        binding.ivBackButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnQuoteCreate.setOnClickListener {
            findNavController().navigate(R.id.action_quoteFragment_to_createQuoteFragment)
        }




    }

    private fun setupObservers() {
        ViewModelProvider(this).get(QuoteViewModel::class.java).let { viewModel ->
            viewModel.text.observe(viewLifecycleOwner) { text ->
                binding.tvQuotes.text = text
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}