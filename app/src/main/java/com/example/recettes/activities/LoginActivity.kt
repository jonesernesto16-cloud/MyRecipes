package com.example.recettes.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.recettes.R
import android.content.Intent
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvError: TextView
    private lateinit var tvGoToRegister: TextView

    // ─────────────────────────────────────────────
    // Données
    // ─────────────────────────────────────────────

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initComponents()
        initListeners()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        etEmail       = findViewById(R.id.etLoginEmail)
        etPassword    = findViewById(R.id.etLoginPassword)
        btnLogin      = findViewById(R.id.btnLogin)
        tvError       = findViewById(R.id.tvLoginError)
        tvGoToRegister = findViewById(R.id.tvGoToRegister)

        dbHelper       = DatabaseHelper(this)
        sessionManager = SessionManager(this)
    }

    private fun initListeners() {

        // Bouton connexion
        btnLogin.setOnClickListener {
            attemptLogin()
        }

        // Lien vers inscription
        tvGoToRegister.setOnClickListener {
            navigateToRegister()
        }
    }

    // ─────────────────────────────────────────────
    // Logique de connexion
    // ─────────────────────────────────────────────

    private fun attemptLogin() {
        // Récupérer les valeurs saisies
        val email    = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Masquer les erreurs précédentes
        hideError()

        // Validation des champs
        if (!validateInputs(email, password)) return

        // Vérification en base de données
        val user = dbHelper.loginUser(email, password)

        if (user != null) {
            // Connexion réussie
            sessionManager.saveSession(
                userId   = user.id,
                username = user.username,
                email    = user.email
            )
            navigateToHome()
        } else {
            // Identifiants incorrects
            showError(getString(R.string.login_error_invalid_credentials))
        }
    }

    // ─────────────────────────────────────────────
    // Validation
    // ─────────────────────────────────────────────

    private fun validateInputs(email: String, password: String): Boolean {
        // Champs vides
        if (email.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.login_error_empty_fields))
            return false
        }

        // Format email invalide
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(getString(R.string.login_error_invalid_email))
            return false
        }

        return true
    }

    // ─────────────────────────────────────────────
    // Gestion des erreurs
    // ─────────────────────────────────────────────

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }

    private fun hideError() {
        tvError.visibility = View.GONE
        tvError.text = ""
    }

    // ─────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}