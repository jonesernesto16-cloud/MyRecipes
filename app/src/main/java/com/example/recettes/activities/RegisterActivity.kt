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
import android.widget.Toast
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.models.User
import com.example.recettes.utils.SessionManager

class RegisterActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvError: TextView
    private lateinit var tvGoToLogin: TextView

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
        setContentView(R.layout.activity_register)

        initComponents()
        initListeners()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        etUsername        = findViewById(R.id.etRegisterUsername)
        etEmail           = findViewById(R.id.etRegisterEmail)
        etPassword        = findViewById(R.id.etRegisterPassword)
        etConfirmPassword = findViewById(R.id.etRegisterConfirmPassword)
        btnRegister       = findViewById(R.id.btnRegister)
        tvError           = findViewById(R.id.tvRegisterError)
        tvGoToLogin       = findViewById(R.id.tvGoToLogin)

        dbHelper       = DatabaseHelper(this)
        sessionManager = SessionManager(this)
    }

    private fun initListeners() {

        btnRegister.setOnClickListener {
            attemptRegister()
        }

        tvGoToLogin.setOnClickListener {
            finish()
            overridePendingTransition(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right
            )
        }
    }

    // ─────────────────────────────────────────────
    // Logique d'inscription
    // ─────────────────────────────────────────────

    private fun attemptRegister() {
        val username        = etUsername.text.toString().trim()
        val email           = etEmail.text.toString().trim()
        val password        = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        hideError()

        if (!validateInputs(username, email, password, confirmPassword)) return

        // Vérification des doublons
        if (dbHelper.isUsernameExists(username)) {
            showError(getString(R.string.register_error_username_exists))
            return
        }

        if (dbHelper.isEmailExists(email)) {
            showError(getString(R.string.register_error_email_exists))
            return
        }

        // Création du compte
        val newUser = User(
            username = username,
            email    = email,
            password = password
        )

        val insertedId = dbHelper.registerUser(newUser)

        if (insertedId != -1L) {
            // Inscription réussie — démarrer la session
            sessionManager.saveSession(
                userId   = insertedId.toInt(),
                username = username,
                email    = email
            )

            Toast.makeText(
                this,
                getString(R.string.register_success),
                Toast.LENGTH_SHORT
            ).show()

            navigateToHome()
        } else {
            showError(getString(R.string.add_recipe_error_save))
        }
    }

    // ─────────────────────────────────────────────
    // Validation
    // ─────────────────────────────────────────────

    private fun validateInputs(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {

        if (username.isEmpty() || email.isEmpty() ||
            password.isEmpty() || confirmPassword.isEmpty()) {
            showError(getString(R.string.register_error_empty_fields))
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(getString(R.string.register_error_invalid_email))
            return false
        }

        if (password.length < 6) {
            showError(getString(R.string.register_error_password_length))
            return false
        }

        if (password != confirmPassword) {
            showError(getString(R.string.register_error_password_mismatch))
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
}