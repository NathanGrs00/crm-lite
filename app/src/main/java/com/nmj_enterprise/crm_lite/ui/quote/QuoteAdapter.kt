package com.nmj_enterprise.crm_lite.ui.quote

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
import java.text.SimpleDateFormat

class QuoteAdapter(
    private val context: Context,
    private val quoteList: List<Quote>,
    private val onQuoteSelected: (Quote?) -> Unit
) : BaseAdapter() {
    private var selectedPosition = -1
    private var quoteName: String = ""

    override fun getCount(): Int = quoteList.size
    override fun getItem(position: Int): Quote = quoteList[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_profile, parent, false)

        // Haal de offerte op
        val quote = quoteList[position]
        // Verwijdericon
        val deleteButton = view.findViewById<ImageView>(R.id.iv_delete_button)
        // Verander de zichtbaarheid van de verwijderknop op basis van de geselecteerde positie
        deleteButton.visibility = if (position == selectedPosition) View.VISIBLE else View.GONE
        deleteButton.setOnClickListener {
            onQuoteSelected(null) // Deselecteer de offerte
            // Toon een bevestigingsdialoog
            AlertDialog.Builder(context)
                .setTitle("Bevestiging")
                .setMessage("Weet u zeker dat u deze offerte wilt verwijderen?")
                .setPositiveButton("Ja") { _, _ ->
                    // Verwijder de offerte
                    deleteQuote(quote)
                }
                .setNegativeButton("Nee", null)
                .show()
        }

        // Haal de naam van de klant op
        val customerController = CustomerController(this.context)
        customerController.getCustomerById(quote.customerId) { result ->
            result.onSuccess { customer ->
                // Formatteer de datum naar dag-maand-jaar
                val formattedDate = SimpleDateFormat("dd-MM-yyyy")
                    // Pak de aanmaakdatum van de offerte
                    .format(quote.createdDate.toDate())
                // Stel de naam van de offerte in, gebruik makend van de klantnaam en de datum
                quoteName = "Offerte_${customer?.fullName ?: "Onbekend"}_$formattedDate"

                // Zet de naam van de offerte in de TextView
                view.findViewById<TextView>(R.id.tv_doc_title).text = quoteName
            }.onFailure {
                // Als de klant niet gevonden kan worden, gebruik een standaard naam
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

            // Stuur de naam van de offerte naar de QuoteCreateActivity
            val intent = Intent(context, QuoteCreateActivity::class.java)
            intent.putExtra("QUOTE_NAME", quoteName)
            context.startActivity(intent)
        }
        view.isActivated = position == selectedPosition

        return view
    }

    private fun getSelectedQuote(): Quote? {
        return if (selectedPosition != -1) quoteList[selectedPosition] else null
    }

    // Functie om een offerte te verwijderen
    private fun deleteQuote(quote: Quote) {
        val quoteController = QuoteController()
        // Verwijder de offerte via de QuoteController, met de offerte ID
        quoteController.deleteQuote(quote.id) { result ->
            result.onSuccess {
                ToastMakerUtils.showShortToast(context, "Offerte verwijderd")
                notifyDataSetChanged() // Vernieuw de lijst
            }.onFailure { exception ->
                ToastMakerUtils.showShortToast(context,
                    "Fout bij verwijderen: ${exception.message}")
            }
        }
    }
}
