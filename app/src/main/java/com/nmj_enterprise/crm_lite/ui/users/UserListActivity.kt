package com.nmj_enterprise.crm_lite.ui.users



import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

        val recyclerView = findViewById<RecyclerView>(R.id.rv_users)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = UserListAdapter(users)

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