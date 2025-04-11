package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Quote

class QuoteAdapter(
    private val context: Context,
    private val quoteList: List<Quote>
) : BaseAdapter() {
    override fun getCount(): Int {
        return quoteList.size
    }

    override fun getItem(position: Int): Quote {
        return quoteList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    // Hier kan je de weergave van de quotes aanpassen.
    override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_profile, parent, false)

        val imageView: ImageView = view.findViewById(R.id.iv_doc_icon)
        val titleView: TextView = view.findViewById(R.id.tv_doc_title)

        val quote = quoteList[position]

        // Hier kan je de afbeelding aanpassen. Voor nu gebruiken we een standaard PDF icoon.
        imageView.setImageResource(R.drawable.ic_pdf)

        // Verander de naam naar de naam van het bestand.
        titleView.text = getFileNameFromUrl(quote.pdf_url)

        return view
    }

    // Functie om de naam van het bestand uit de URL te halen.
    private fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/")
    }
}