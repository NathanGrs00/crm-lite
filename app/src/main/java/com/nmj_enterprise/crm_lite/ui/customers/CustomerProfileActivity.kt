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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import com.google.firebase.Timestamp
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.Document
import com.nmj_enterprise.crm_lite.model.Product
import com.nmj_enterprise.crm_lite.model.Quote
import com.nmj_enterprise.crm_lite.ui.documents.DocumentAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteAdapter

class CustomerProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile)

        // TODO: Verander foto op basis van de desbetreffende klant.
        val ivProfilePicture = findViewById<ImageView>(R.id.iv_profile_picture)
        ivProfilePicture.setImageDrawable(
            AppCompatResources.getDrawable(
                this,
                R.drawable.test_image_user
            )
        )

        val btnCustomerDetails = findViewById<Button>(R.id.btn_customerdetails)
        btnCustomerDetails.setOnClickListener {
            val intent = Intent(this, CustomerDetailsActivity::class.java)
            startActivity(intent)
        }

        // ListView voor documenten
        // Zorgen dat de listview de juiste data heeft, maakt gebruik van de DocumentAdapter.
        val lvDocuments: ListView = findViewById(R.id.lv_documents)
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
        val quotesList = listOf(
            //TODO: Wijzig naar dynamische lijst van alle offertes van een klant.
            Quote(
                "1",
                "2",
                "5",
                "Standaard",
                Timestamp.now(),
                Timestamp.now(),
                listOf(Product("1", "2", "DienstTest")),
                25.00,
                50.00,
                "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            ),
            Quote(
                "1",
                "2",
                "5",
                "Standaard",
                Timestamp.now(),
                Timestamp.now(),
                listOf(Product("1", "2", "DienstTest")),
                25.00,
                50.00,
                "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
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
            // TODO: Voeg document toe aan de klant.
        } else {
            Toast.makeText(this, "Geen document geselecteerd", Toast.LENGTH_SHORT).show()
        }
    }
}