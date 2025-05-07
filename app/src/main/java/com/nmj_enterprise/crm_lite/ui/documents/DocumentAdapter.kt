package com.nmj_enterprise.crm_lite.ui.documents

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Document

class DocumentAdapter(
    private val context: Context,
    private val documentsList: List<Document>
) : BaseAdapter() {
    // Deze functies zijn nodig om de BaseAdapter te laten werken.
    // Nodig om te weten hoeveel items er zijn in de lijst.
    override fun getCount(): Int {
        return documentsList.size
    }

    // Nodig om het item op een bepaalde positie te krijgen.
    override fun getItem(position: Int): Document {
        return documentsList[position]
    }

    // Nodig om de ID van het item te krijgen. Hier gebruiken we de positie als parameter.
    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    // position: De positie van het item in de lijst.
    // convertView: De oude view die hergebruikt kan worden.
    // parent: De ViewGroup waar de nieuwe view aan toegevoegd kan worden.
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        // Hier maken we de view aan. Als er al een view is, gebruiken we die.
        // Anders maken we een nieuwe view aan met de layout van het item.
        val view: View = convertView ?: LayoutInflater.from(context).inflate(
            // xml bestand voor de layout van het item.
            R.layout.list_item_profile,
            // De parent is de ViewGroup waar de nieuwe view aan toegevoegd kan worden.
            parent,
            // false betekent dat we de view niet meteen aan de parent toevoegen.
            false)

        // Hier halen we de elementen uit de layout.
        val imageView: ImageView = view.findViewById(R.id.iv_doc_icon)
        val titleView: TextView = view.findViewById(R.id.tv_doc_title)

        // Hier halen we het document op uit de lijst met documenten.
        val document = documentsList[position]

        // Verander de afbeelding naar het juiste documenttype.
        val iconRes = when (document.type.lowercase()) {
            "pdf" -> R.drawable.ic_pdf
            "docx" -> R.drawable.ic_word
            "txt" -> R.drawable.ic_txt
            else -> R.drawable.ic_document
        }
        // Pas de afbeelding aan in de ImageView.
        imageView.setImageResource(iconRes)

        // Verander de naam naar de naam van het bestand.
        titleView.text = getFileNameFromUrl(document.url)

        // Geef de view terug.
        return view
    }

    // Functie om de naam van het bestand uit de URL te halen.
    private fun getFileNameFromUrl(url: String): String {
        return url.substringAfterLast("/")
    }
}