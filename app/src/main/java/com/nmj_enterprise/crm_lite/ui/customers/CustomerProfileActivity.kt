package com.nmj_enterprise.crm_lite.ui.customers

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.MotionEvent
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.model.Document
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.model.QuoteLine
import com.nmj_enterprise.crm_lite.ui.documents.DocumentAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteAdapter

class CustomerProfileActivity : AppCompatActivity() {
    override fun onCreate( savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile)

        // Roept customerController aan om functies te gebruiken.
        val customerController = CustomerController()
        // Haal de klantId op uit de intent.
        // TODO: Haal commentaar weg als customerId uit de intent is gehaald.
        // val customerId = intent.getStringExtra("customerId")!!
        val customerId = "1" // TODO: Haal deze regel weg als customerId uit de intent is gehaald.
        // Haal de klant op uit de database.
        val customerResult = customerController.getCustomerById(customerId)
        val customer = customerResult.getOrNull()

        val tvCustomerName = findViewById<TextView>(R.id.tv_customerprofile_name)
        tvCustomerName.text = customer?.fullName

        // Laadt de profielfoto van de klant in de ImageView.
        val ivProfilePicture = findViewById<ImageView>(R.id.iv_profile_picture)

        if (customer != null) {
            if (customer.logoUrl.isNotBlank()){
                Glide.with(this)
                    .load(customer.logoUrl)
                    .placeholder(R.drawable.test_image_user)
                    .error(R.drawable.test_image_user)
                    .into(ivProfilePicture)
            } else {
                ivProfilePicture.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.test_image_user))
            }
        } else {
            Toast.makeText(this, "Customer not found", Toast.LENGTH_SHORT).show()
            finish()
        }


        val btnCustomerDetails = findViewById<Button>(R.id.btn_customerdetails)
        btnCustomerDetails.setOnClickListener {
            val intent = Intent(this, CustomerDetailsActivity::class.java)
            intent.putExtra("customerId", customerId)
            startActivity(intent)
        }

        // ListView voor documenten
        // Zorgen dat de listview de juiste data heeft, maakt gebruik van de DocumentAdapter.
        val lvDocuments: ListView = findViewById(R.id.lv_documents)
        //TODO: Haal commentaar weg als documentController is geïmplementeerd
        //documentController.getDocumentList(customerId)
        val documentsList = listOf(
            //TODO: Wijzig naar dynamische lijst van alle documenten van een klant.
            Document(
                "1",
                "2",
                "5",
                "pdf",
                Timestamp.now(),
                "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            ),
            Document(
                "2",
                "2",
                "5",
                "docx",
                Timestamp.now(),
                "https://mag.wcoomd.org/uploads/2018/05/blank.docx"
            )
        )

        // Zet de adapter van de listview naar de DocumentAdapter.
        val documentAdapter = DocumentAdapter(this, documentsList)
        lvDocuments.adapter = documentAdapter

        val btnNewDocument = findViewById<Button>(R.id.btn_document_new)
        btnNewDocument.setOnClickListener {
            // Gaat naar functie, die "*/*" documenten kan ophalen.
            pickDocument.launch("*/*")
        }

        // --- ListView voor offertes ---
        // Zorgen dat de listview de juiste data heeft, maakt gebruik van de QuoteAdapter.
        val lvQuotes: ListView = findViewById(R.id.lv_quotes)
        // TODO: Haal commentaar weg als quoteController is geïmplementeerd
        // quoteController.getQuoteList(customerId)
        val quotesList = listOf(
            //TODO: Wijzig naar dynamische lijst van alle offertes van een klant.
            Quote(
                id = "1",
                userId = "2",
                customerId = "5",
                template = "Standaard",
                createdDate = Timestamp.now(),
                expirationDate = Timestamp.now(),
                lineItems = listOf(QuoteLine("1", 2, 30.00, 21.00)),
                subtotal = 25.00,
                total = 50.00,
                pdfUrl = "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            ),
            Quote(
                id = "2",
                userId = "2",
                customerId = "5",
                template = "Standaard",
                createdDate = Timestamp.now(),
                expirationDate = Timestamp.now(),
                lineItems = listOf(QuoteLine("1", 2, 30.00, 21.00)),
                subtotal = 25.00,
                total = 50.00,
                pdfUrl = "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            )
        )

        // Zet de adapter van de listview naar de QuoteAdapter.
        val quoteAdapter = QuoteAdapter(this, quotesList) { quote ->
            if (quote != null) {
                println("Quote selected: ${quote.id}")
            }
        }
        lvQuotes.adapter = quoteAdapter

        val btnNewQuote = findViewById<Button>(R.id.btn_quote_new)
        btnNewQuote.setOnClickListener {
            //TODO: Verzend naar scherm om een nieuwe offerte aan te maken.
        }

        // --- Notitieveld ---
        val notes = findViewById<EditText>(R.id.et_notesfield)
        if (customer != null) {
            notes.setText(customer.notes)
        }
        notes.movementMethod = ScrollingMovementMethod()

        // Listener om te voorkomen dat de scroll van de EditText wordt geblokkeerd.
        notes.setOnTouchListener { v, event ->
            // Voorkom dan dat de parent view de touch event gebruikt.
            v.parent.requestDisallowInterceptTouchEvent(true)
            // Als de actie stopt, dan kan de parent weer de touch event gebruiken.
            if (event.action == MotionEvent.ACTION_UP) {
                v.parent.requestDisallowInterceptTouchEvent(false)
                v.performClick()
            }
            false
        }
    }

    // Deze functie haalt een document op van de telefoon.
    // registerForActivityResult() registreert een activiteit die een resultaat teruggeeft.
    // ActivityResultContracts.GetContent() krijgt "*/*" als parameter en kan elk type document ophalen.
    private val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        // uri is de URI van het geselecteerde document.
        if(uri != null) {
            // Toast zorgt ervoor dat de gebruiker een melding krijgt dat het document is toegevoegd.
            Toast.makeText(this, "Document toegevoegd: $uri", Toast.LENGTH_SHORT).show()
            // TODO: Voeg document toe aan de klant. Met DocumentController.
        } else {
            Toast.makeText(this, "Geen document geselecteerd", Toast.LENGTH_SHORT).show()
        }
    }
}