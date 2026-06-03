package com.example.recettes.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.recettes.R
import android.content.Intent
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.utils.SessionManager

class HomeActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var tvWelcome: TextView
    private lateinit var tvRecipeCount: TextView
    private lateinit var btnViewRecipes: Button
    private lateinit var btnAddRecipe: Button
    private lateinit var tvLogout: TextView

    // ─────────────────────────────────────────────
    // Données
    // ─────────────────────────────────────────────

    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DatabaseHelper

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        initComponents()
        initListeners()
        loadUserData()
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir le compteur à chaque retour sur cet écran
        updateRecipeCount()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        tvWelcome      = findViewById(R.id.tvWelcome)
        tvRecipeCount  = findViewById(R.id.tvRecipeCount)
        btnViewRecipes = findViewById(R.id.btnViewRecipes)
        btnAddRecipe   = findViewById(R.id.btnAddRecipe)
        tvLogout       = findViewById(R.id.tvLogout)

        sessionManager = SessionManager(this)
        dbHelper       = DatabaseHelper(this)
    }

    private fun initListeners() {

        btnViewRecipes.setOnClickListener {
            startActivity(Intent(this, RecipesListActivity::class.java))
            overridePendingTransition(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
            )
        }

        btnAddRecipe.setOnClickListener {
            startActivity(Intent(this, AddRecipeActivity::class.java))
            overridePendingTransition(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
            )
        }

        tvLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    // ─────────────────────────────────────────────
    // Chargement des données
    // ─────────────────────────────────────────────

    private fun loadUserData() {
        val username = sessionManager.getUsername()
        tvWelcome.text = getString(R.string.home_welcome, username)
        updateRecipeCount()
    }

    private fun updateRecipeCount() {
        val count = dbHelper.getAllRecipes().size
        tvRecipeCount.text = count.toString()
    }

    // ─────────────────────────────────────────────
    // Déconnexion
    // ─────────────────────────────────────────────

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout_dialog_title))
            .setMessage(getString(R.string.logout_dialog_message))
            .setPositiveButton(getString(R.string.logout_confirm)) { _, _ ->
                performLogout()
            }
            .setNegativeButton(getString(R.string.logout_cancel), null)
            .show()
    }

    private fun performLogout() {
        sessionManager.clearSession()

        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    // ─────────────────────────────────────────────
    // Bouton retour désactivé sur Home
    // ─────────────────────────────────────────────

    override fun onBackPressed() {
        // Empêcher le retour vers le splash ou login
        showLogoutDialog()
    }
}