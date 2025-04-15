package com.nmj_enterprise.crm_lite

import android.os.Bundle
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.nmj_enterprise.crm_lite.databinding.ActivityMainBinding
import com.nmj_enterprise.crm_lite.model.Product

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val product = Product("1", "2", "ProductTest", "Dit is een test", 25.00, 20.00)
        val fbDatabase = Firebase.firestore
        fbDatabase.collection("product").add(product)

        fbDatabase.collection("product").get()
            .addOnSuccessListener { result->
                for (document in result) {
                    val product = document.toObject(Product::class.java)
                    println("Product: $product")
                }
            }.addOnFailureListener { e->
                println("Error getting documents: $e")
            }

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        navView.setupWithNavController(navController)
    }
}