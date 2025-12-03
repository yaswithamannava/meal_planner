package com.example.nutritionlogger

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.nutritionlogger.databinding.ActivityMainBinding
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.android.material.bottomnavigation.BottomNavigationView

class MealPlannerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            // Check if user is authenticated
            val currentUser = Firebase.auth.currentUser
            if (currentUser == null) {
                // User not logged in, redirect to AuthActivity
                val intent = Intent(this, AuthActivity::class.java)
                startActivity(intent)
                finish()
                return
            }

            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Setup toolbar safely
            try {
                setSupportActionBar(binding.toolbar)
                supportActionBar?.apply {
                    title = "Meal Planner"
                    setDisplayShowTitleEnabled(true)
                }
            } catch (e: Exception) {
                // If toolbar setup fails, continue without it for now
                android.util.Log.e("MealPlannerActivity", "Toolbar setup failed: ${e.message}")
            }

            // Setup navigation safely
            try {
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
                val navController = navHostFragment.navController

                val navView: BottomNavigationView = binding.navView
                navView.setupWithNavController(navController)
            } catch (e: Exception) {
                android.util.Log.e("MealPlannerActivity", "Navigation setup failed: ${e.message}")
                // If navigation setup fails, go back to auth
                val intent = Intent(this, AuthActivity::class.java)
                startActivity(intent)
                finish()
                return
            }

            // Handle back button press - exit app since this is the main screen
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // This is the main app screen, so just close the app
                    finish()
                }
            })

        } catch (e: Exception) {
            android.util.Log.e("MealPlannerActivity", "Activity creation failed: ${e.message}")
            // If anything fails, go back to auth
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        return try {
            menuInflater.inflate(R.menu.main_menu, menu)
            true
        } catch (e: Exception) {
            android.util.Log.e("MealPlannerActivity", "Menu creation failed: ${e.message}")
            false
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                // Navigate to profile screen
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.action_logout -> {
                Firebase.auth.signOut()
                val intent = Intent(this, AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}