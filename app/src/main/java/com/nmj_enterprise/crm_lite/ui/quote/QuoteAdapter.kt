package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.model.Quote
import java.text.SimpleDateFormat
import java.util.Locale

class QuoteAdapter(
    private val context: Context,
    private val quoteList: List<Quote>,
    private val onQuoteSelected: (Quote?) -> Unit
) : BaseAdapter() {
    private var selectedPosition = -1

    override fun getCount(): Int = quoteList.size
    override fun getItem(position: Int): Quote = quoteList[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_profile, parent, false)

        val quote = quoteList[position]

        val customerController = CustomerController()
        customerController.getCustomerById(quote.customerId) { result ->
            result.onSuccess { customer ->
                val formattedDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(quote.createdDate.toDate())
                val quoteName = "Offerte_${customer?.fullName ?: "Onbekend"}_$formattedDate"

                // Update the UI with the fetched name
                view.findViewById<TextView>(R.id.tv_doc_title).text = quoteName
            }.onFailure {
                view.findViewById<TextView>(R.id.tv_doc_title).text = "Onbekende_Offerte"
            }
        }

        // Toon PDF icoon en bestandsnaam
        view.findViewById<ImageView>(R.id.iv_doc_icon).setImageResource(R.drawable.ic_pdf)

        // Selectie weergeven
        if (position == selectedPosition) {
            view.setBackgroundResource(R.drawable.bg_listitem_selector)
        } else {
            view.setBackgroundResource(0)
        }

        // Klik listener voor selectie
        view.setOnClickListener {
            selectedPosition = if (position == selectedPosition) -1 else position // Deselecteer functie
            notifyDataSetChanged()
            onQuoteSelected(getSelectedQuote()) // Informeer de fragment over de (de)selectie
        }
        view.isActivated = position == selectedPosition

        return view
    }

    private fun getSelectedQuote(): Quote? {
        return if (selectedPosition != -1) quoteList[selectedPosition] else null
    }
}
