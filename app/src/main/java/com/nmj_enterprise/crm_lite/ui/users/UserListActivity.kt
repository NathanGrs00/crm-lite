package com.nmj_enterprise.crm_lite.ui.users

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.nmj_enterprise.crm_lite.MainActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import com.nmj_enterprise.crm_lite.repository.UserRepository
import com.nmj_enterprise.crm_lite.utils.ToastMakerUtils
import java.util.Locale

// Lijst van gebruikers, voor de admin
class UserListActivity : AppCompatActivity() {

    // Globale variabelen
    private lateinit var adapter: UserListAdapter
    private lateinit var originalUsers: List<User>
    private val filteredUsers = mutableListOf<User>()
    private lateinit var searchView: SearchView
    private lateinit var searchButton: ImageView
    private lateinit var cancelButton: ImageView
    private lateinit var listView: ListView
    private lateinit var loadingDialog: LoadingScreenService
    private var selectedUser: User? = null

    // OnCreate functie, wordt aangeroepen bij het starten van de activity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Zet de layout voor deze activity
        setContentView(R.layout.activity_user_list)

        // Initialiseer het laadscherm
        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")

        // Laad de gebruikerslijst.
        initViews()
        setupUserList()
        setupSearchFunctionality()

        // Knop om een nieuwe gebruiker toe te voegen
        val btnNewUser = findViewById<Button>(R.id.btn_add_user)
        btnNewUser.setOnClickListener {
            val intent = Intent(this, UserMutateActivity::class.java)
            startActivity(intent)
        }
        // Knop om in te loggen als geselecteerde gebruiker
        val btnEditUser = findViewById<Button>(R.id.btn_select_user)
        btnEditUser.setOnClickListener {
            // wordt uitgevoerd als er een gebruiker is geselecteerd
            selectedUser?.let { user ->
                loginAsUser(user)
            } ?: ToastMakerUtils.showShortToast(this, "Selecteer een gebruiker")
        }
    }

    private fun initViews() {
        searchView = findViewById(R.id.sv_search_users)
        searchButton = findViewById(R.id.iv_search_button3)
        cancelButton = findViewById(R.id.iv_cancel_search)
        listView = findViewById(R.id.lv_user_list)
    }

    private fun setupUserList() {
        val userRepository = UserRepository()
        adapter = UserListAdapter(this, filteredUsers)
        listView.adapter = adapter

        // Krijg de gebruikerslijst van de repository
        // adminId is hardcoded naar 1
        // Als er later meerdere admins komen, moet dit dynamisch worden.
        userRepository.getUserListByAdminId("1") { result ->
            result.onSuccess { users ->
                // Zet de lijst in de variabele.
                originalUsers = users
                filteredUsers.clear()
                filteredUsers.addAll(originalUsers)
                adapter.notifyDataSetChanged()
                loadingDialog.dismiss()
            }
            result.onFailure {
                // Als er een fout is, laat het weten aan de gebruiker.
                ToastMakerUtils.showShortToast(this,
                    "Er is iets misgegaan bij het ophalen van de gebruikers.")
                loadingDialog.dismiss()
            }

            // gebruiker selecteren - geselecteerde persoon tonen
            listView.setOnItemClickListener { parent, view, position, _ ->
                selectedUser = filteredUsers[position]
                // Reset vorige selectie
                for (i in 0 until parent.childCount) {
                    parent.getChildAt(i)?.isActivated = false
                }
                // Markeer huidige item als geselecteerd
                view.isActivated = true
            }
        }
    }

    private fun setupSearchFunctionality() {
        // Initial state
        searchView.visibility = View.GONE
        cancelButton.visibility = View.GONE

        // Zoekknop functie
        searchButton.setOnClickListener { showSearch() }

        // Annuleer zoeken functie
        cancelButton.setOnClickListener { hideSearch() }

        // zoekbalk om te zoeken
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterUsers(newText)
                return true
            }
        })

        searchView.setOnCloseListener {
            hideSearch()
            true
        }
    }

    // toont zoekknop en verbergt zoekbalk
    private fun showSearch() {
        searchView.visibility = View.VISIBLE
        cancelButton.visibility = View.VISIBLE
        searchButton.visibility = View.GONE
        searchView.requestFocus()
    }

    // verbergt zoekbalk en toont zoekknop weer
    private fun hideSearch() {
        searchView.setQuery("", false)
        searchView.visibility = View.GONE
        cancelButton.visibility = View.GONE
        searchButton.visibility = View.VISIBLE
        searchView.clearFocus()
        filterUsers(null)
    }

    // filtert lijst aan de hand van ingevoerde informatie
    private fun filterUsers(query: String?) {
        val searchText = query?.trim()?.lowercase(Locale.ROOT) ?: ""

        filteredUsers.clear()
        filteredUsers.addAll(
            if (searchText.isEmpty()) {
                originalUsers
            } else {
                originalUsers.filter { user ->
                    user.companyName.lowercase(Locale.ROOT).contains(searchText)
                }
            }
        )
        adapter.notifyDataSetChanged()
    }

    private fun loginAsUser(user: User) {
        val firebaseAuth = FirebaseAuth.getInstance()

        firebaseAuth.signInWithEmailAndPassword(user.email, user.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    ToastMakerUtils.showShortToast(
                        this,
                        "Failed to log in as ${user.companyName}: ${task.exception?.message}"
                    )
                }
            }
    }
}