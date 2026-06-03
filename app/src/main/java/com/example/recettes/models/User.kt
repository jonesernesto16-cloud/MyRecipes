package com.example.recettes.models

/**
 * Modèle de données représentant un utilisateur.
 *
 * @param id       Identifiant unique généré par SQLite
 * @param username Nom d'utilisateur choisi à l'inscription
 * @param email    Adresse email (unique)
 * @param password Mot de passe de l'utilisateur
 */
data class User(
    val id: Int = 0,
    val username: String,
    val email: String,
    val password: String
)