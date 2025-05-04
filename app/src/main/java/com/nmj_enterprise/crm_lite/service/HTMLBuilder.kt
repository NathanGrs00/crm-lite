package com.nmj_enterprise.crm_lite.service

import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.User
import java.text.SimpleDateFormat
import java.util.Locale

// Klasse om HTML-template te vullen voor offertes
class HTMLBuilder {
    // Vraagt customer, user en quote modellen voor informatie, productMap voor productinformatie
    fun buildQuoteHTML(
        customer: Customer,
        user: User,
        quote: Quote,
        // De string zal de productId's bevatten, de waarde is een Product object
        productMap: Map<String, Product>
        // Hij geeft een string terug, die de HTML code bevat
    ): String {
        // Rows zijn alle productregels in de offerte, die worden samengevoegd tot een enkele string
        val rows = quote.productQuantities.entries.joinToString("") { (productId, quantity) ->
            // Voor elke productregel in de offerte, wordt het product opgehaald uit de productMap
            val product = productMap[productId]
            // De benodigde informatie wordt berekend.
            val unitPrice = product?.price ?: 0.0
            val lineNet = unitPrice * quantity
            val lineTax = lineNet * (product?.taxPercent ?: 0.0) / 100
            val lineGross = lineNet + lineTax
            // De HTML code voor de productregel wordt gemaakt
            """
            <tr>
                <td>${product?.name}</td>
                <td>${product?.description}</td>
                <td>${quantity}</td>
                <td>${"%.2f".format(unitPrice)}</td>
                <td>${"%.2f".format(product?.taxPercent ?: 0.0)}</td>
                <td>${"%.2f".format(lineGross)}</td>
            </tr>
            """
        }

        // Hier worden de subtotalen en totaalbedragen berekend
        val subtotal = quote.productQuantities.entries.sumOf { (productId, quantity) ->
            val unitPrice = productMap[productId]?.price ?: 0.0
            unitPrice * quantity
        }
        val totalTax = quote.productQuantities.entries.sumOf { (productId, quantity) ->
            val unitPrice = productMap[productId]?.price ?: 0.0
            val taxPercent = productMap[productId]?.taxPercent ?: 0.0
            unitPrice * quantity * taxPercent / 100
        }
        val total = subtotal + totalTax

        val dateFormatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val formattedDate = dateFormatter.format(quote.createdDate.toDate())

        val userImageHtml = if (user.logoUrl.isNotEmpty()) {
            """<img src="data:image/jpeg;base64,${user.logoUrl}" alt="User Image" style="width: 100px; height: auto; float: left; margin-right: 20px;" />"""
        } else ""

        // Hier wordt de HTML code voor de offerte gemaakt, de variabelen worden ingevuld met de gegevens van de offerte, klant en gebruiker
        return """
            <html>
                <head>
                    <style>
                        body {
                            font-family: Montserrat;
                            padding: 20px;
                        }
                        h1 {
                            text-align: center;
                        }
                        table {
                            width: 100%;
                            border-collapse: collapse;
                            margin-top: 20px;
                        }
                        th, td {
                            border: 1px solid #ccc;
                            padding: 8px;
                            text-align: left;
                        }
                        th {
                            background-color: #f0f0f0;
                        }
                    </style>
                </head>
                <body>
                    $userImageHtml
                    <h1>Offerte</h1>
                    <div style="display: flex; justify-content: space-between;">
                        <div>
                            <strong>${customer.fullName}</strong><br>
                            ${customer.street} ${customer.houseNumber}<br>
                            ${customer.postalCode} ${customer.place}<br>
                            ${customer.country}<br>
                        </div>
                        
                        <div style="text-align: right;">
                            <strong>${user.companyName}</strong><br>
                            ${user.street} ${user.houseNumber}<br>
                            ${user.postalCode} ${user.place}<br>
                            ${user.country}<br><br>
                            Telefoon: ${user.phone}<br>
                            E-mail: ${user.email}<br>
                            Website: ${user.website}<br><br>
                            KVK: ${user.kvkNumber}<br>
                            BTW: ${user.btwNumber}<br>
                            IBAN: ${user.ibanNumber}
                        </div>    
                    </div>
                    <p>
                        Klantnummer: ${customer.id} <br>
                        Offertenummer: ${quote.id} <br>
                        Offertedatum: $formattedDate
                    </p><br><br><br><br><br><br>
                    <p>
                        <strong>Geachte heer / mevrouw</strong><br><br>
                        Naar aanleiding van uw verzoek, stuur ik u hierbij graag een zakelijk voorstel.
                    </p> <br>
                    <table>
                        <thead>
                            <tr>
                                <th>Product</th>
                                <th>Omschrijving</th>
                                <th>Aantal</th>
                                <th>Prijs p.p.</th>
                                <th>BTW %</th>
                                <th>Totaal</th>
                            </tr>    
                        </thead>
                        <tbody>
                            $rows
                        </tbody>    
                    </table>
                    <p style="text-align:right;">
                        Subtotaal: ${"%.2f".format(subtotal)}<br>
                        BTW: ${"%.2f".format(totalTax)}<br>
                        <strong>Total: ${"%.2f".format(total)}</strong>    
                    </p>    
                </body>
            </html>
        """.trimIndent()
    } // trimIndent() zorgt ervoor dat de HTML code netjes is ingesprongen.
}