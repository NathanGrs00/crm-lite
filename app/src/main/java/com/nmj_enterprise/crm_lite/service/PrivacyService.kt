package com.nmj_enterprise.crm_lite.service

import android.app.Activity
import android.content.Intent
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils

class PrivacyService(private val activity: Activity) {
    // Functie om een privacybeleid bevestigingsdialoog weer te geven.
    // onAccepted wordt aangeroepen als de gebruiker akkoord gaat met het privacybeleid.
    fun showPrivacyConfirmation(onAccepted: () -> Unit) {
        // Inflate de xml layout voor het dialoogvenster.
        val dialogView = activity.layoutInflater.inflate(R.layout.dialogue_privacy, null)
        // Vind de benodigde elementen in de layout.
        val textView = dialogView.findViewById<TextView>(R.id.tv_privacy)
        val btnAccept = dialogView.findViewById<View>(R.id.btn_accept)
        val btnDecline = dialogView.findViewById<View>(R.id.btn_decline)

        // Haal de string op uit de TextView en maak een SpannableString.
        val message = SpannableString(textView.text)
        // Defineer de tekst die klikbaar moet zijn.
        val start = message.indexOf("privacybeleid")
        val end = start + "privacybeleid".length

        // Maak een klikbaar deel van de tekst.
        val clickableSpan = object : ClickableSpan() {
            // Wanneer de gebruiker op de tekst klikt, wordt de browser geopend met de opgegeven URL.
            override fun onClick(widget: View) {
                // Vervang dit door de URL van het privacybeleid als de website er is.
                val url = "https://google.com"
                // Start een intent om de browser te openen.
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                activity.startActivity(intent)
            }
        }
        // Voeg de klikbare span toe aan de SpannableString.
        // SPAN_EXCLUSIVE_EXCLUSIVE zorgt ervoor dat de klikbare tekst niet wordt beïnvloed door andere spans.
        message.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        // Zet de nieuwe SpannableString in de TextView.
        textView.text = message
        // Zorg ervoor dat de klikbare tekst ook daadwerkelijk klikbaar is.
        textView.movementMethod = LinkMovementMethod.getInstance()

        // Maak een AlertDialog aan met de opgegeven view.
        val dialog = AlertDialog.Builder(activity)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        // Zorg ervoor dat de knoppen in de dialoog werken.
        btnAccept.setOnClickListener {
            // Als de gebruiker akkoord gaat, wordt de callback uitgevoerd. (onAccepted).
            // Dit stuurt de gebruiker naar de registratiepagina.
            dialog.dismiss()
            onAccepted()
        }

        // Als de gebruiker niet akkoord gaat, wordt de dialoog gesloten en een melding weergegeven.
        btnDecline.setOnClickListener {
            dialog.dismiss()
            ToastMakerUtils.showShortToast(activity, "U moet akkoord gaan met het privacybeleid om verder te gaan.")
        }

        // Toon de dialoog.
        dialog.show()
    }
}