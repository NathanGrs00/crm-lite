package com.nmj_enterprise.crm_lite.ui.users

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.controller.UserController
import com.nmj_enterprise.crm_lite.model.User
import com.nmj_enterprise.crm_lite.repository.UserRepository
import java.util.Locale

class UserListActivity : AppCompatActivity() {

    private lateinit var adapter: UserListAdapter
    private lateinit var originalUsers: List<User>
    private val filteredUsers = mutableListOf<User>()
    private lateinit var searchView: SearchView
    private lateinit var searchButton: ImageView
    private lateinit var cancelButton: ImageView
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        initViews()
        setupUserList()
        setupSearchFunctionality()

        val btnNewUser = findViewById<ImageView>(R.id.btn_add_user)
        btnNewUser.setOnClickListener {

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

        userRepository.getUserListByAdminId("1") { result ->
            result.onSuccess { users ->
                originalUsers = users
                filteredUsers.clear()
                filteredUsers.addAll(originalUsers)
                adapter.notifyDataSetChanged()
            }
            result.onFailure {
                Toast.makeText(
                    this,
                    "Er is iets misgegaan bij het ophalen van de gebruikers.",
                    Toast.LENGTH_SHORT
                ).show()
            }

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