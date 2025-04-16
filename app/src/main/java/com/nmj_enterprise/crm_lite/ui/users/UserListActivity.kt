package com.nmj_enterprise.crm_lite.ui.users

import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nmj_enterprise.crm_lite.R
import com.nmj_enterprise.crm_lite.model.User

class UserListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        // Dummy data gebaseerd op je User class
        val users = listOf(
            User(
                id = "1",
                companyName = "Van Baars Finance",
                logoUrl = "https://example.com/logos/vanbaars.jpg"
            ),
            User(
                id = "2",
                companyName = "Dijkstra Accountants",
                logoUrl = ""
            ),

        )
        val recyclerView = findViewById<ListView>(R.id.lv_user_list)
        recyclerView.adapter = UserListAdapter(this, users)

        // Zoekfunctionaliteit
        findViewById<ImageView>(R.id.imageView).setOnClickListener {
            showSearchDialog()
        }
    }
    private fun showSearchDialog() {
        // Implementeer je zoekfunctionaliteit hier
        Toast.makeText(this, "Zoeken naar gebruikers", Toast.LENGTH_SHORT).show()
    }
}