package com.nmj_enterprise.crm_lite.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
import java.io.File

// Deze klasse is verantwoordelijk voor het verzenden van e-mails
class EmailSender(private val context: Context) {
    // Deze functie verzendt een offerte naar de klant via e-mail
    fun sendQuoteTo(customer: Customer,
                    user: User,
                    pdfFile: File
    ){
        // Maak een URI voor het PDF-bestand met behulp van FileProvider
        // Dit is nodig om toegang te krijgen tot het bestand vanuit een andere applicatie
        // Zie het als een soort "link" naar het bestand dat we willen verzenden
        val pdfUri: Uri = FileProvider.getUriForFile(
            // Context om resources te verkrijgen
            context,
            // Dit is de naam van de FileProvider die we hebben gedefinieerd in het manifest
            "${context.packageName}.fileprovider",
            // Het bestand dat we willen verzenden
            pdfFile
        )
        // Maak een intent aan om een e-mail te verzenden
        val intent = Intent(Intent.ACTION_SEND).apply {
            // Stel het type in op PDF
            type = "application/pdf"
            // Geef het e-mailadres van de klant mee. Dit moet een array zijn.
            putExtra(Intent.EXTRA_EMAIL, arrayOf(customer.email))
            // Geef het onderwerp van de e-mail mee
            putExtra(Intent.EXTRA_SUBJECT, "Offerte van ${user.companyName}")
            // Geef de tekst van de e-mail op
            putExtra(
                Intent.EXTRA_TEXT,
                // De tekst is gemaakt met behulp van een template
                """
                Beste ${customer.fullName},
                
                Bijgaand zend ik u de offerte voor de door u gevraagde werkzaamheden.
                
                Met vriendelijke groet,
                ${user.companyName}
                """.trimIndent()
            )
            // Voeg de PDF toe als bijlage
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            // Geeft toestemming om de bijlage te lezen
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // Controleer of er een applicatie is die de intent kan verwerken
        if (intent.resolveActivity(context.packageManager) != null) {
            // Start de intent om de e-mail te verzenden,
            // gebruik een chooser om de gebruiker te laten kiezen welke applicatie hij wil gebruiken
            context.startActivity(Intent.createChooser(intent, "Verzend offerte via..."))
        } else {
            // Als er geen applicatie is gevonden, geef een melding weer
            ToastMakerUtils.showShortToast(context, "Geen e-mail applicatie gevonden")
        }
    }
}