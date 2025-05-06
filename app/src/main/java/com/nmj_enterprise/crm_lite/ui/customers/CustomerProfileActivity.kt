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
import androidx.core.content.res.ResourcesCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.CustomerController
import com.nmj_enterprise.crm_lite.controller.PdfController
import com.nmj_enterprise.crm_lite.controller.ProductController
import com.nmj_enterprise.crm_lite.controller.QuoteController
import com.nmj_enterprise.crm_lite.model.Customer
import com.nmj_enterprise.crm_lite.model.Document
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.service.ImagePickerService
import com.nmj_enterprise.crm_lite.ui.documents.DocumentAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteAdapter
import com.nmj_enterprise.crm_lite.ui.quote.QuoteCreateActivity

class CustomerProfileActivity : AppCompatActivity() {
    private var customer: Customer? = null
    private lateinit var loadingDialog: LoadingScreenService
    private val imagePickerService = ImagePickerService()
    private val customerController = CustomerController(this)

    override fun onCreate( savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        setContentView(R.layout.activity_customer_profile)

        val userId = FirebaseAuth.getInstance().uid
            ?: // Als er geen gebruiker is ingelogd, stop de uitvoering
            return

        // Haal de klantId op uit de intent. Dit kan niet null zijn,
        // omdat deze altijd wordt meegegeven vanuit de vorige activiteit.
        val customerId = intent.getStringExtra("customerId")!!
        // Haal de klant op uit de database.
        customerController.getCustomerById(customerId) { result ->
            result.onSuccess { fetchedCustomer ->
                if (fetchedCustomer != null) {
                    customer = fetchedCustomer
                    loadCustomerData()
                    loadingDialog.dismiss()
                } else {
                    // De klant is niet gevonden, geef een foutmelding weer.
                    Toast.makeText(this, "Klant niet gevonden", Toast.LENGTH_SHORT).show()
                    loadingDialog.dismiss()
                    finish()
                }
            }.onFailure {
                Toast.makeText(this, "Fout bij het ophalen van klantgegevens", Toast.LENGTH_SHORT).show()
                loadingDialog.dismiss()
                finish()
            }
        }

        val btnCustomerDetails = findViewById<Button>(R.id.btn_customerdetails)
        btnCustomerDetails.setOnClickListener {
            val intent = Intent(this, CustomerDetailsActivity::class.java)
            intent.putExtra("customerId", customerId)
            startActivity(intent)
        }

        val btnCustomerNotes = findViewById<Button>(R.id.btn_notes_save)
        btnCustomerNotes.setOnClickListener{
            val savedNotes = findViewById<EditText>(R.id.et_notesfield)
            val customerController = CustomerController(this)
            customer?.notes = savedNotes.text.toString()
            customerController.updateCustomer(customer!!) { result ->
                result.onSuccess {
                    Toast.makeText(this, "Notities opgeslagen", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(this, "Fout bij het opslaan van notities", Toast.LENGTH_SHORT).show()
                }
            }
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
                "https://mag.wcoomd.org/uploads/2018/05/blank.pdf"
            ),
            Document(
                "2",
                "2",
                "5",
                "docx",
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
        val quoteController = QuoteController()
        quoteController.getQuoteListByCustomerId(userId, customerId) { result ->
            result.onSuccess { quotes ->
                val quoteAdapter = QuoteAdapter(this, quotes) { quote ->
                    if (quote != null) {
                        val userRepository = UserRepository()
                        val productController = ProductController(this)

                        // Fetch the user
                        userRepository.getUserById(userId) { userResult ->
                            userResult.onSuccess { user ->
                                // Fetch the customer
                                customerController.getCustomerById(quote.customerId) { customerResult ->
                                    customerResult.onSuccess customerOnSuccess@{ customer ->
                                        if (customer == null) {
                                            Toast.makeText(
                                                this,
                                                "Geen klant gevonden",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@customerOnSuccess
                                        }

                                        // Fetch products for the quote
                                        val productIds = quote.productQuantities.keys
                                        productController.getProductsByIds(productIds) { productResult ->
                                            productResult.onSuccess { products ->
                                                val productMap = products.associateBy { it.id }

                                                // Generate and send the quote
                                                val pdfController = PdfController()
                                                pdfController.generateAndSendQuote(
                                                    this,
                                                    customer,
                                                    user,
                                                    quote,
                                                    productMap
                                                )
                                            }.onFailure { exception ->
                                                Toast.makeText(
                                                    this,
                                                    "Fout bij het ophalen van producten: ${exception.message}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }.onFailure { exception ->
                                        Toast.makeText(
                                            this,
                                            "Fout bij het ophalen van de klant: ${exception.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }.onFailure { exception ->
                                Toast.makeText(
                                    this,
                                    "Fout bij het ophalen van de gebruiker: ${exception.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
                lvQuotes.adapter = quoteAdapter
            }.onFailure {
                Toast.makeText(this, "Fout bij het ophalen van offertes", Toast.LENGTH_SHORT).show()
            }
        }


        val btnNewQuote = findViewById<Button>(R.id.btn_quote_new)
        btnNewQuote.setOnClickListener {
            val intent = Intent(this, QuoteCreateActivity::class.java)
            intent.putExtra("customerId", customerId)
            startActivity(intent)
        }

        val btnBack = findViewById<ImageView>(R.id.iv_back_button)
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadCustomerData() {
        val tvCustomerName = findViewById<TextView>(R.id.tv_customerprofile_name)
        // Laadt de profielfoto van de klant in de ImageView.
        val ivProfilePicture = findViewById<ImageView>(R.id.iv_profile_picture)
        val notes = findViewById<EditText>(R.id.et_notesfield)

        // --- Notitieveld ---
        notes.setText(customer?.notes)
        notes.movementMethod = ScrollingMovementMethod()

        customer?.let {
            tvCustomerName.text = it.fullName
            if (it.logoUrl.isEmpty()) {
                ivProfilePicture.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.test_image_user, null)
                )
            } else {
                val bitmap = imagePickerService.loadImageFromBase64(it.logoUrl)
                bitmap?.let { bmp ->
                    Glide.with(this).load(bmp).into(ivProfilePicture)
                }
            }
        }
        setupNotesScrolling(notes)
    }

    private fun setupNotesScrolling(notes: EditText) {
        notes.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)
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