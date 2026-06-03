package com.example.recettes.models

/**
 * Représente une image associée à une recette.
 *
 * @param id        Identifiant unique de l'image
 * @param recipeId  ID de la recette parente (clé étrangère)
 * @param imagePath Chemin absolu du fichier image sur le device
 * @param isCover   true si c'est l'image de couverture principale
 * @param position  Ordre d'affichage dans le carousel (0 = premier)
 * @param createdAt Date d'ajout au format "yyyy-MM-dd HH:mm:ss"
 */
data class RecipeImage(
    val id: Int = 0,
    val recipeId: Int,
    val imagePath: String,
    val isCover: Boolean = false,
    val position: Int = 0,
    val createdAt: String = ""
)