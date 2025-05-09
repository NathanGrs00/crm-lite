package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

class CustomerListAdapter(
    context: Context,
    private val customers: MutableList<Customer>, // Lijst van klanten om weer te geven
    private val onCustomerSelected: (Customer?) -> Unit // Callback om de juiste klant te krijgen
    // Unit representateert een lege waarde zoals void in Java. In Kotlin kan je dit ook returnen
) : ArrayAdapter<Customer>(context, 0, customers) {

    // Standaard is dit -1, om aan te geven dat er geen klant is geselecteerd
    private var selectedPosition: Int = -1

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_customer, parent, false)

        val customer = getItem(position) ?: return view
        val imagePickerService = ImagePickerService() // Service om afbeeldingen in te laden.

        val nameView = view.findViewById<TextView>(R.id.tv_customer_name)
        val imageView = view.findViewById<ImageView>(R.id.iv_customer_image)

        nameView.text = customer.fullName

        // Als de logoUrl leeg is, gebruik dan een standaard afbeelding
        if (customer.logoUrl.isEmpty()) {
            // Hier kan je een standaard afbeelding instellen
            imageView.setImageResource(R.drawable.test_image_user)
        } else {
            // zo niet, maak dan een bitmap van de base64 string
            val bitmap = imagePickerService.loadImageFromBase64(customer.logoUrl)
            // Als de bitmap niet null is, stel deze dan in als afbeelding
            if (bitmap != null) {
                // Een bitmap is een afbeelding in het geheugen, zie het als een soort grid van pixels.
                imageView.setImageBitmap(bitmap)
            } else {
                // Als de bitmap null is, gebruik dan een standaard afbeelding
                imageView.setImageResource(R.drawable.test_image_user)
            }
        }

        val purpleColor = ContextCompat.getColor(context, R.color.secondary_purple_light)

        // Als de positie die is meegegeven gelijk is aan de geselecteerde positie,
        // stel dan de achtergrond in op de geselecteerde kleur
        if (position == selectedPosition) {
            view.setBackgroundResource(R.drawable.selected_border)
        } else
            // Anders stel de achtergrond in op de standaard kleur
            view.setBackgroundColor(purpleColor)

        // Als er een item is geselecteerd,
        view.setOnClickListener{
            // zet de positie op de selectedPosition.
            selectedPosition = position
            // Dit is nodig om de UI bij te werken.
            notifyDataSetChanged()
            // Roep de callback aan met de geselecteerde klant
            onCustomerSelected(getSelectedCustomer())
        }

        // Verwijdericon
        val deleteButton = view.findViewById<ImageView>(R.id.iv_delete_button)
        // Verander de zichtbaarheid van de verwijderknop op basis van de geselecteerde positie
        deleteButton.visibility = if (position == selectedPosition) View.VISIBLE else View.GONE
        deleteButton.setOnClickListener {
            onCustomerSelected(null) // Deselecteer de klant
            // Toon een bevestigingsdialoog
            AlertDialog.Builder(context)
                .setTitle("Bevestiging")
                .setMessage("Weet u zeker dat u deze klant wilt verwijderen?")
                .setPositiveButton("Ja") { _, _ ->
                    // Verwijder de klant
                    deleteCustomer(customer)
                }
                .setNegativeButton("Nee", null)
                .show()
        }
        return view
    }

    // Methode om de geselecteerde klant op te halen, dit kan leeg zijn
    fun getSelectedCustomer(): Customer? {
        // Als de geselecteerde positie niet -1 is, haal dan het item op
        // getItem hoort bij de ArrayAdapter class.
        return if (selectedPosition != -1) getItem(selectedPosition) else null
    }

    private fun deleteCustomer(customer: Customer) {
        val customerController = CustomerController(context)
        // Verwijder de klant via de customerController, met de klant ID
        customerController.deleteCustomer(customer.id) { result ->
            result.onSuccess {
                ToastMakerUtils.showShortToast(context, "Klant verwijderd")
                notifyDataSetChanged() // Vernieuw de lijst
            }.onFailure { exception ->
                ToastMakerUtils.showShortToast(context,
                    "Fout bij verwijderen: ${exception.message}")
            }
        }
    }
}