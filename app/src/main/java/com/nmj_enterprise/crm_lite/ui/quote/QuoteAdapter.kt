package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Quote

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

        // Toon PDF icoon en bestandsnaam
        view.findViewById<ImageView>(R.id.iv_doc_icon).setImageResource(R.drawable.ic_pdf)
        view.findViewById<TextView>(R.id.tv_doc_title).text = getFileNameFromUrl(quote.pdf_url)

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

    private fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/").ifEmpty { "Offerte_${System.currentTimeMillis()}" }
    }

    private fun getSelectedQuote(): Quote? {
        return if (selectedPosition != -1) quoteList[selectedPosition] else null
    }
}

    // Functie om de naam van het bestand uit de URL te halen.
    private fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/")
    }
