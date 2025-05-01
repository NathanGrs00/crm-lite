package com.nmj_enterprise.crm_lite.ui.users

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ListView
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.service.LoadingScreenService
import java.util.Locale

class UserListActivity : AppCompatActivity() {

    private lateinit var adapter: UserListAdapter
    private lateinit var originalUsers: List<User>
    private val filteredUsers = mutableListOf<User>()
    private lateinit var searchView: SearchView
    private lateinit var searchButton: ImageView
    private lateinit var cancelButton: ImageView
    private lateinit var listView: ListView
    private lateinit var loadingDialog: LoadingScreenService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        loadingDialog = LoadingScreenService()
        loadingDialog.show(supportFragmentManager, "loading")
        //TODO: Add dismiss after list is loaded.

        initViews()
        setupUserList()
        setupSearchFunctionality()
    }

    private fun initViews() {
        searchView = findViewById(R.id.sv_search_users)
        searchButton = findViewById(R.id.iv_search_button3)
        cancelButton = findViewById(R.id.iv_cancel_search)
        listView = findViewById(R.id.lv_user_list)
    }

    private fun setupUserList() {
        originalUsers = listOf(
            User(
                id = "1",
                companyName = "Van Baars Finance",
                logoUrl = "https://example.com/logos/vanbaars.jpg"
            ),
            User(
                id = "2",
                companyName = "Dijkstra Accountants",
                logoUrl = ""
            )
        )

        filteredUsers.addAll(originalUsers)
        adapter = UserListAdapter(this, filteredUsers)
        listView.adapter = adapter


        // gebruiker selecteren - geselecteerde persoon tonen
        listView.setOnItemClickListener { parent, view, position, id ->
            // Reset vorige selectie
            for (i in 0 until parent.childCount) {
                parent.getChildAt(i)?.isActivated = false
            }
            // Markeer huidige item als geselecteerd
            view.isActivated = true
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
}