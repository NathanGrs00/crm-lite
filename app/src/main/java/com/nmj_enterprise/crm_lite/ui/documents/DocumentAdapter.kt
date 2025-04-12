package com.nmj_enterprise.crm_lite.ui.documents

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Document

class DocumentAdapter(
    private val context: Context,
    private val documentsList: List<Document>
) : BaseAdapter() {
    override fun getCount(): Int {
        return documentsList.size
    }

    override fun getItem(position: Int): Document {
        return documentsList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    // Hier kan je de weergave van het document aanpassen.
    override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_profile, parent, false)

        val imageView: ImageView = view.findViewById(R.id.iv_doc_icon)
        val titleView: TextView = view.findViewById(R.id.tv_doc_title)

        val document = documentsList[position]

        // Verander de afbeelding naar het juiste documenttype.
        val iconRes = when (document.type.lowercase()) {
            "pdf" -> R.drawable.ic_pdf
            "docx" -> R.drawable.ic_word
            "txt" -> R.drawable.ic_txt
            else -> R.drawable.ic_document
        }
        // Hier kan je de afbeelding aanpassen. Voor nu gebruiken we een standaard PDF icoon.
        imageView.setImageResource(iconRes)

        // Verander de naam naar de naam van het bestand.
        titleView.text = getFileNameFromUrl(document.url)

        return view
    }

    // Functie om de naam van het bestand uit de URL te halen.
    private fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/")
    }
}