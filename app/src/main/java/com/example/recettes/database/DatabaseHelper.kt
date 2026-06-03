package com.example.recettes.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.recettes.models.Recipe
import com.example.recettes.models.RecipeImage
import com.example.recettes.models.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DatabaseHelper — Couche d'accès aux données SQLite.
 * Gère trois tables :
 * - users          (authentification)
 * - recipes        (recettes)
 * - recipe_images  (images des recettes)
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {

        // ── Configuration ──────────────────────────────
        private const val DATABASE_NAME    = "cuisine_recipes.db"
        private const val DATABASE_VERSION = 2

        // ── Table users ────────────────────────────────
        const val TABLE_USERS          = "users"
        const val COL_USER_ID          = "id"
        const val COL_USER_USERNAME    = "username"
        const val COL_USER_EMAIL       = "email"
        const val COL_USER_PASSWORD    = "password"

        // ── Table recipes ──────────────────────────────
        const val TABLE_RECIPES        = "recipes"
        const val COL_ID               = "id"
        const val COL_NAME             = "name"
        const val COL_PREP_TIME        = "prep_time"
        const val COL_DIFFICULTY       = "difficulty"
        const val COL_INGREDIENTS      = "ingredients"
        const val COL_INSTRUCTIONS     = "instructions"

        // ── Table recipe_images ────────────────────────
        const val TABLE_IMAGES         = "recipe_images"
        const val COL_IMG_ID           = "id"
        const val COL_IMG_RECIPE_ID    = "recipe_id"
        const val COL_IMG_PATH         = "image_path"
        const val COL_IMG_IS_COVER     = "is_cover"
        const val COL_IMG_POSITION     = "position"
        const val COL_IMG_CREATED_AT   = "created_at"
    }

    // ─────────────────────────────────────────────────
    // Création des tables
    // ─────────────────────────────────────────────────

    override fun onCreate(db: SQLiteDatabase) {
        createUsersTable(db)
        createRecipesTable(db)
        createImagesTable(db)
        seedInitialRecipes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createImagesTable(db)
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // Activer les clés étrangères
        db.setForeignKeyConstraintsEnabled(true)
    }

    // ─────────────────────────────────────────────────
    // Création table users
    // ─────────────────────────────────────────────────

    private fun createUsersTable(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                $COL_USER_ID       INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_USERNAME TEXT    NOT NULL UNIQUE,
                $COL_USER_EMAIL    TEXT    NOT NULL UNIQUE,
                $COL_USER_PASSWORD TEXT    NOT NULL
            )
        """.trimIndent()
        db.execSQL(query)
    }

    // ─────────────────────────────────────────────────
    // Création table recipes
    // ─────────────────────────────────────────────────

    private fun createRecipesTable(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS $TABLE_RECIPES (
                $COL_ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME         TEXT    NOT NULL,
                $COL_PREP_TIME    TEXT    NOT NULL,
                $COL_DIFFICULTY   TEXT    NOT NULL,
                $COL_INGREDIENTS  TEXT    NOT NULL,
                $COL_INSTRUCTIONS TEXT    NOT NULL
            )
        """.trimIndent()
        db.execSQL(query)
    }

    // ─────────────────────────────────────────────────
    // Création table recipe_images
    // ─────────────────────────────────────────────────

    private fun createImagesTable(db: SQLiteDatabase) {
        val query = """
            CREATE TABLE IF NOT EXISTS $TABLE_IMAGES (
                $COL_IMG_ID         INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_IMG_RECIPE_ID  INTEGER NOT NULL,
                $COL_IMG_PATH       TEXT    NOT NULL,
                $COL_IMG_IS_COVER   INTEGER DEFAULT 0,
                $COL_IMG_POSITION   INTEGER DEFAULT 0,
                $COL_IMG_CREATED_AT TEXT    NOT NULL,
                FOREIGN KEY ($COL_IMG_RECIPE_ID)
                    REFERENCES $TABLE_RECIPES($COL_ID)
                    ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(query)
    }

    // ─────────────────────────────────────────────────
    // AUTHENTIFICATION — Inscription
    // ─────────────────────────────────────────────────

    fun registerUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_USERNAME, user.username.trim())
            put(COL_USER_EMAIL,    user.email.trim().lowercase())
            put(COL_USER_PASSWORD, user.password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun isEmailExists(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USER_EMAIL = ?",
            arrayOf(email.trim().lowercase()),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun isUsernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_USER_ID),
            "$COL_USER_USERNAME = ?",
            arrayOf(username.trim()),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // ─────────────────────────────────────────────────
    // AUTHENTIFICATION — Connexion
    // ─────────────────────────────────────────────────

    fun loginUser(email: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COL_USER_EMAIL = ? AND $COL_USER_PASSWORD = ?",
            arrayOf(email.trim().lowercase(), password),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                User(
                    id       = it.getInt(it.getColumnIndexOrThrow(COL_USER_ID)),
                    username = it.getString(it.getColumnIndexOrThrow(COL_USER_USERNAME)),
                    email    = it.getString(it.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    password = it.getString(it.getColumnIndexOrThrow(COL_USER_PASSWORD))
                )
            } else null
        }
    }

    // ─────────────────────────────────────────────────
    // RECETTES — CRUD complet
    // ─────────────────────────────────────────────────

    fun getAllRecipes(): List<Recipe> {
        val list = mutableListOf<Recipe>()
        val db   = readableDatabase
        val cursor = db.query(
            TABLE_RECIPES, null, null, null, null, null, "$COL_NAME ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Recipe(
                        id           = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        name         = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                        prepTime     = it.getString(it.getColumnIndexOrThrow(COL_PREP_TIME)),
                        difficulty   = it.getString(it.getColumnIndexOrThrow(COL_DIFFICULTY)),
                        ingredients  = it.getString(it.getColumnIndexOrThrow(COL_INGREDIENTS)),
                        instructions = it.getString(it.getColumnIndexOrThrow(COL_INSTRUCTIONS))
                    )
                )
            }
        }
        return list
    }

    fun getRecipeById(recipeId: Int): Recipe? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RECIPES, null,
            "$COL_ID = ?",
            arrayOf(recipeId.toString()),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                Recipe(
                    id           = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                    name         = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                    prepTime     = it.getString(it.getColumnIndexOrThrow(COL_PREP_TIME)),
                    difficulty   = it.getString(it.getColumnIndexOrThrow(COL_DIFFICULTY)),
                    ingredients  = it.getString(it.getColumnIndexOrThrow(COL_INGREDIENTS)),
                    instructions = it.getString(it.getColumnIndexOrThrow(COL_INSTRUCTIONS))
                )
            } else null
        }
    }

    fun addRecipe(recipe: Recipe): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME,         recipe.name)
            put(COL_PREP_TIME,    recipe.prepTime)
            put(COL_DIFFICULTY,   recipe.difficulty)
            put(COL_INGREDIENTS,  recipe.ingredients)
            put(COL_INSTRUCTIONS, recipe.instructions)
        }
        return db.insert(TABLE_RECIPES, null, values)
    }

    fun deleteRecipe(recipeId: Int): Boolean {
        val db = writableDatabase
        return db.delete(
            TABLE_RECIPES,
            "$COL_ID = ?",
            arrayOf(recipeId.toString())
        ) > 0
    }

    // ─────────────────────────────────────────────────
    // IMAGES — CRUD complet
    // ─────────────────────────────────────────────────

    /**
     * Ajoute une image pour une recette.
     * @return L'ID de la ligne insérée ou -1 si erreur
     */
    fun addImage(image: RecipeImage): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_IMG_RECIPE_ID,  image.recipeId)
            put(COL_IMG_PATH,       image.imagePath)
            put(COL_IMG_IS_COVER,   if (image.isCover) 1 else 0)
            put(COL_IMG_POSITION,   image.position)
            put(COL_IMG_CREATED_AT, getCurrentDateTime())
        }
        return db.insert(TABLE_IMAGES, null, values)
    }

    /**
     * Récupère toutes les images d'une recette, triées par position.
     */
    fun getImagesForRecipe(recipeId: Int): List<RecipeImage> {
        val list   = mutableListOf<RecipeImage>()
        val db     = readableDatabase
        val cursor = db.query(
            TABLE_IMAGES,
            null,
            "$COL_IMG_RECIPE_ID = ?",
            arrayOf(recipeId.toString()),
            null, null,
            "$COL_IMG_POSITION ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    RecipeImage(
                        id        = it.getInt(it.getColumnIndexOrThrow(COL_IMG_ID)),
                        recipeId  = it.getInt(it.getColumnIndexOrThrow(COL_IMG_RECIPE_ID)),
                        imagePath = it.getString(it.getColumnIndexOrThrow(COL_IMG_PATH)),
                        isCover   = it.getInt(it.getColumnIndexOrThrow(COL_IMG_IS_COVER)) == 1,
                        position  = it.getInt(it.getColumnIndexOrThrow(COL_IMG_POSITION)),
                        createdAt = it.getString(it.getColumnIndexOrThrow(COL_IMG_CREATED_AT))
                    )
                )
            }
        }
        return list
    }

    /**
     * Récupère uniquement l'image de couverture d'une recette.
     */
    fun getCoverImage(recipeId: Int): RecipeImage? {
        val db     = readableDatabase
        val cursor = db.query(
            TABLE_IMAGES,
            null,
            "$COL_IMG_RECIPE_ID = ? AND $COL_IMG_IS_COVER = 1",
            arrayOf(recipeId.toString()),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) {
                RecipeImage(
                    id        = it.getInt(it.getColumnIndexOrThrow(COL_IMG_ID)),
                    recipeId  = it.getInt(it.getColumnIndexOrThrow(COL_IMG_RECIPE_ID)),
                    imagePath = it.getString(it.getColumnIndexOrThrow(COL_IMG_PATH)),
                    isCover   = true,
                    position  = it.getInt(it.getColumnIndexOrThrow(COL_IMG_POSITION)),
                    createdAt = it.getString(it.getColumnIndexOrThrow(COL_IMG_CREATED_AT))
                )
            } else null
        }
    }

    /**
     * Supprime une image par son ID.
     */
    fun deleteImage(imageId: Int): Boolean {
        val db = writableDatabase
        return db.delete(
            TABLE_IMAGES,
            "$COL_IMG_ID = ?",
            arrayOf(imageId.toString())
        ) > 0
    }

    /**
     * Supprime toutes les images d'une recette.
     */
    fun deleteAllImagesForRecipe(recipeId: Int): Boolean {
        val db = writableDatabase
        return db.delete(
            TABLE_IMAGES,
            "$COL_IMG_RECIPE_ID = ?",
            arrayOf(recipeId.toString())
        ) > 0
    }

    /**
     * Définit une image comme image de couverture.
     * Retire l'ancien statut cover avant d'appliquer le nouveau.
     */
    fun setCoverImage(recipeId: Int, imageId: Int) {
        val db = writableDatabase

        val resetValues = ContentValues().apply {
            put(COL_IMG_IS_COVER, 0)
        }
        db.update(
            TABLE_IMAGES,
            resetValues,
            "$COL_IMG_RECIPE_ID = ?",
            arrayOf(recipeId.toString())
        )

        val coverValues = ContentValues().apply {
            put(COL_IMG_IS_COVER, 1)
        }
        db.update(
            TABLE_IMAGES,
            coverValues,
            "$COL_IMG_ID = ?",
            arrayOf(imageId.toString())
        )
    }

    /**
     * Retourne le nombre d'images pour une recette.
     */
    fun getImageCount(recipeId: Int): Int {
        val db     = readableDatabase
        val cursor = db.query(
            TABLE_IMAGES,
            arrayOf(COL_IMG_ID),
            "$COL_IMG_RECIPE_ID = ?",
            arrayOf(recipeId.toString()),
            null, null, null
        )
        val count = cursor.count
        cursor.close()
        return count
    }

    // ─────────────────────────────────────────────────
    // Utilitaires
    // ─────────────────────────────────────────────────

    private fun getCurrentDateTime(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(Date())
    }

    // ─────────────────────────────────────────────────
    // Données initiales
    // ─────────────────────────────────────────────────

    private fun seedInitialRecipes(db: SQLiteDatabase) {
        val recipes = listOf(
            Recipe(
                name = "Poulet DG",
                prepTime = "60 min",
                difficulty = "Moyen",
                ingredients = """
                    - 1 poulet entier coupé en morceaux
                    - 3 bananes plantains mûres
                    - 2 carottes
                    - 1 poivron rouge
                    - 1 poivron vert
                    - 2 tomates
                    - 2 oignons
                    - 3 gousses d'ail
                    - Huile de palme
                    - Sel, poivre, piment
                    - Cube d'assaisonnement
                """.trimIndent(),
                instructions = """
                    1. Mariner le poulet avec l'ail, le sel, le poivre et les épices pendant 30 min.
                    2. Faire frire les morceaux de poulet jusqu'à dorure.
                    3. Éplucher et couper les plantains en rondelles. Les faire frire séparément.
                    4. Dans une grande poêle, faire revenir les oignons dans l'huile de palme.
                    5. Ajouter les tomates, les poivrons et les carottes. Laisser mijoter 10 min.
                    6. Incorporer le poulet frit dans la sauce. Mélanger délicatement.
                    7. Ajouter les plantains frits. Couvrir et laisser mijoter 15 min.
                    8. Rectifier l'assaisonnement et servir chaud.
                """.trimIndent()
            ),
            Recipe(
                name = "Ndolé",
                prepTime = "90 min",
                difficulty = "Difficile",
                ingredients = """
                    - 500g de feuilles de ndolé (amarantes amères)
                    - 300g de viande de bœuf
                    - 200g de crevettes séchées
                    - 150g d'arachides grillées
                    - 2 oignons
                    - 4 gousses d'ail
                    - 1 morceau de gingembre
                    - Huile de palme
                    - Sel et piment
                    - Cube d'assaisonnement
                """.trimIndent(),
                instructions = """
                    1. Laver les feuilles de ndolé plusieurs fois pour enlever l'amertume.
                    2. Faire bouillir les feuilles 20 min, égoutter et presser pour enlever l'eau.
                    3. Piler les arachides grossièrement. Réserver.
                    4. Faire revenir la viande coupée en dés avec l'ail et le gingembre.
                    5. Ajouter les crevettes séchées et les oignons émincés.
                    6. Incorporer les feuilles de ndolé dans la poêle. Bien mélanger.
                    7. Ajouter les arachides pilées et l'huile de palme.
                    8. Couvrir et laisser mijoter 25 min à feu doux.
                    9. Servir chaud avec du plantain bouilli ou du pain.
                """.trimIndent()
            ),
            Recipe(
                name = "Spaghetti Bolognaise",
                prepTime = "45 min",
                difficulty = "Facile",
                ingredients = """
                    - 400g de spaghetti
                    - 500g de viande hachée de bœuf
                    - 2 tomates fraîches
                    - 1 boîte de concentré de tomates
                    - 1 oignon
                    - 3 gousses d'ail
                    - 1 carotte
                    - Huile d'olive
                    - Sel, poivre, herbes de Provence
                    - Parmesan râpé
                """.trimIndent(),
                instructions = """
                    1. Faire revenir l'oignon et l'ail émincés dans l'huile d'olive.
                    2. Ajouter la viande hachée. Faire cuire jusqu'à ce qu'elle soit dorée.
                    3. Incorporer les tomates fraîches coupées et le concentré de tomates.
                    4. Ajouter la carotte râpée, le sel, le poivre et les herbes.
                    5. Laisser mijoter la sauce à feu doux pendant 25 min.
                    6. Faire cuire les spaghetti al dente selon les instructions du paquet.
                    7. Égoutter les pâtes et les mélanger à la sauce bolognaise.
                    8. Servir avec du parmesan râpé.
                """.trimIndent()
            ),
            Recipe(
                name = "Crêpes Maison",
                prepTime = "30 min",
                difficulty = "Facile",
                ingredients = """
                    - 250g de farine
                    - 3 œufs
                    - 500ml de lait
                    - 2 cuillères à soupe de sucre
                    - 1 pincée de sel
                    - 2 cuillères à soupe de beurre fondu
                    - 1 sachet de sucre vanillé
                    - Huile pour la poêle
                """.trimIndent(),
                instructions = """
                    1. Dans un grand bol, mélanger la farine, le sucre, le sel et la vanille.
                    2. Creuser un puits au centre et y casser les œufs.
                    3. Mélanger progressivement en ajoutant le lait petit à petit.
                    4. Ajouter le beurre fondu et mélanger jusqu'à obtenir une pâte lisse.
                    5. Laisser reposer la pâte 20 min à température ambiante.
                    6. Chauffer une poêle légèrement huilée à feu moyen.
                    7. Verser une louche de pâte et faire tourner la poêle pour étaler.
                    8. Cuire 1 à 2 min par côté jusqu'à légère dorure.
                    9. Servir avec confiture, miel ou chocolat fondu.
                """.trimIndent()
            ),
            Recipe(
                name = "Riz Sauté aux Légumes",
                prepTime = "25 min",
                difficulty = "Facile",
                ingredients = """
                    - 300g de riz cuit (de préférence de la veille)
                    - 2 œufs
                    - 1 carotte
                    - 100g de petits pois
                    - 1 poivron rouge
                    - 3 oignons verts
                    - 3 cuillères à soupe de sauce soja
                    - 2 gousses d'ail
                    - Huile de sésame
                    - Sel et poivre
                """.trimIndent(),
                instructions = """
                    1. Préparer tous les légumes : couper la carotte et le poivron en petits dés.
                    2. Chauffer l'huile dans un wok ou grande poêle à feu vif.
                    3. Faire revenir l'ail haché 30 secondes.
                    4. Ajouter la carotte et le poivron. Faire sauter 3 min.
                    5. Pousser les légumes sur le côté, ajouter les œufs battus et brouiller.
                    6. Incorporer le riz cuit. Mélanger énergiquement.
                    7. Ajouter les petits pois et la sauce soja. Mélanger.
                    8. Terminer avec l'huile de sésame et les oignons verts émincés.
                    9. Servir immédiatement bien chaud.
                """.trimIndent()
            )
        )

        recipes.forEach { recipe ->
            val values = ContentValues().apply {
                put(COL_NAME,         recipe.name)
                put(COL_PREP_TIME,    recipe.prepTime)
                put(COL_DIFFICULTY,   recipe.difficulty)
                put(COL_INGREDIENTS,  recipe.ingredients)
                put(COL_INSTRUCTIONS, recipe.instructions)
            }
            db.insert(TABLE_RECIPES, null, values)
        }
    }
}