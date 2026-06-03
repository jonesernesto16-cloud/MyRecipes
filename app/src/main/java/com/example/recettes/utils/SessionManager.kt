package com.example.recettes.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * SessionManager — Gestion de la session utilisateur.
 * Utilise SharedPreferences pour persister l'état de connexion
 * entre les redémarrages de l'application.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME          = "cuisine_session"
        private const val KEY_IS_LOGGED_IN    = "is_logged_in"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_USERNAME        = "username"
        private const val KEY_EMAIL           = "email"
    }

    // ─────────────────────────────────────────────────
    // Sauvegarder la session après connexion réussie
    // ─────────────────────────────────────────────────

    /**
     * Enregistre les informations de session de l'utilisateur connecté.
     * Appelé après une connexion ou inscription réussie.
     */
    fun saveSession(userId: Int, username: String, email: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            apply()
        }
    }

    // ─────────────────────────────────────────────────
    // Vérifier si un utilisateur est connecté
    // ─────────────────────────────────────────────────

    /**
     * @return true si un utilisateur est actuellement connecté
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // ─────────────────────────────────────────────────
    // Récupérer les informations de session
    // ─────────────────────────────────────────────────

    /**
     * @return L'ID de l'utilisateur connecté, ou -1 si non connecté
     */
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    /**
     * @return Le nom d'utilisateur de l'utilisateur connecté
     */
    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }

    /**
     * @return L'email de l'utilisateur connecté
     */
    fun getEmail(): String {
        return prefs.getString(KEY_EMAIL, "") ?: ""
    }

    // ─────────────────────────────────────────────────
    // Déconnexion — Effacer la session
    // ─────────────────────────────────────────────────

    /**
     * Efface toutes les données de session.
     * Appelé lors de la déconnexion de l'utilisateur.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}