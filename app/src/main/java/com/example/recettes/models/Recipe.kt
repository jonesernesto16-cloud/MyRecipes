package com.example.recettes.models

/**
 * Modèle de données représentant une recette de cuisine.
 *
 * @param id          Identifiant unique (généré par SQLite, 0 par défaut pour une nouvelle recette)
 * @param name        Nom de la recette
 * @param prepTime    Temps de préparation (ex: "30 min")
 * @param difficulty  Niveau de difficulté (ex: "Facile", "Moyen", "Difficile")
 * @param ingredients Liste des ingrédients sous forme de texte (séparés par des sauts de ligne)
 * @param instructions Étapes de préparation sous forme de texte (séparées par des sauts de ligne)
 */
data class Recipe(
    val id: Int = 0,
    val name: String,
    val prepTime: String,
    val difficulty: String,
    val ingredients: String,
    val instructions: String
)