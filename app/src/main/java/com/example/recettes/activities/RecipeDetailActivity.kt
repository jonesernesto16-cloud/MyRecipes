package com.example.recettes.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.R
import com.example.recettes.adapters.ImageSliderAdapter
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.models.Recipe
import com.example.recettes.models.RecipeImage

class RecipeDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RECIPE_ID = "extra_recipe_id"
    }

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var recyclerViewImages:   RecyclerView
    private lateinit var imgDetailPlaceholder: ImageView
    private lateinit var tvDetailName:         TextView
    private lateinit var tvDetailPrepTime:     TextView
    private lateinit var tvDetailDifficulty:   TextView
    private lateinit var tvDetailIngredients:  TextView
    private lateinit var tvDetailInstructions: TextView
    private lateinit var tvDetailImageCount:   TextView
    private lateinit var tvImageIndicator:     TextView
    private lateinit var layoutImageIndicator: LinearLayout
    private lateinit var btnDetailBack:        RelativeLayout

    // ─────────────────────────────────────────────
    // Données
    // ─────────────────────────────────────────────

    private lateinit var dbHelper:      DatabaseHelper
    private lateinit var imageAdapter:  ImageSliderAdapter
    private var currentImagePosition:  Int = 0

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe_detail)

        initComponents()
        loadRecipe()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        recyclerViewImages   = findViewById(R.id.recyclerViewImages)
        imgDetailPlaceholder = findViewById(R.id.imgDetailPlaceholder)
        tvDetailName         = findViewById(R.id.tvDetailName)
        tvDetailPrepTime     = findViewById(R.id.tvDetailPrepTime)
        tvDetailDifficulty   = findViewById(R.id.tvDetailDifficulty)
        tvDetailIngredients  = findViewById(R.id.tvDetailIngredients)
        tvDetailInstructions = findViewById(R.id.tvDetailInstructions)
        tvDetailImageCount   = findViewById(R.id.tvDetailImageCount)
        tvImageIndicator     = findViewById(R.id.tvImageIndicator)
        layoutImageIndicator = findViewById(R.id.layoutImageIndicator)
        btnDetailBack        = findViewById(R.id.btnDetailBack)

        dbHelper = DatabaseHelper(this)

        btnDetailBack.setOnClickListener { onBackPressed() }
    }

    // ─────────────────────────────────────────────
    // Chargement
    // ─────────────────────────────────────────────

    private fun loadRecipe() {
        val recipeId = intent.getIntExtra(EXTRA_RECIPE_ID, -1)

        if (recipeId == -1) {
            Toast.makeText(this, "Recette introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val recipe = dbHelper.getRecipeById(recipeId)
        val images = dbHelper.getImagesForRecipe(recipeId)

        if (recipe != null) {
            displayRecipe(recipe)
            setupImageCarousel(images)
        } else {
            Toast.makeText(this, "Recette introuvable", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // ─────────────────────────────────────────────
    // Affichage recette
    // ─────────────────────────────────────────────

    private fun displayRecipe(recipe: Recipe) {
        tvDetailName.text         = recipe.name
        tvDetailPrepTime.text     = recipe.prepTime
        tvDetailDifficulty.text   = recipe.difficulty
        tvDetailIngredients.text  = recipe.ingredients
        tvDetailInstructions.text = recipe.instructions
    }

    // ─────────────────────────────────────────────
    // Carousel d'images
    // ─────────────────────────────────────────────

    private fun setupImageCarousel(images: List<RecipeImage>) {
        tvDetailImageCount.text = images.size.toString()

        if (images.isEmpty()) {
            // Afficher le placeholder
            recyclerViewImages.visibility   = View.GONE
            imgDetailPlaceholder.visibility = View.VISIBLE
            layoutImageIndicator.visibility = View.GONE
            return
        }

        // Masquer le placeholder
        imgDetailPlaceholder.visibility = View.GONE
        recyclerViewImages.visibility   = View.VISIBLE

        // Configurer l'adaptateur
        imageAdapter = ImageSliderAdapter(this, images)

        val layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        recyclerViewImages.layoutManager = layoutManager
        recyclerViewImages.adapter       = imageAdapter

        // Snap pour effet carousel page par page
        val snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(recyclerViewImages)

        // Afficher l'indicateur si plusieurs images
        if (images.size > 1) {
            layoutImageIndicator.visibility = View.VISIBLE
            updateImageIndicator(1, images.size)

            // Écouter le scroll pour mettre à jour l'indicateur
            recyclerViewImages.addOnScrollListener(
                object : RecyclerView.OnScrollListener() {
                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)
                        val firstVisible = layoutManager.findFirstVisibleItemPosition()
                        if (firstVisible.toLong() != RecyclerView.NO_ID &&
                            firstVisible != currentImagePosition) {
                            currentImagePosition = firstVisible
                            updateImageIndicator(firstVisible + 1, images.size)
                        }
                    }
                }
            )
        }
    }

    private fun updateImageIndicator(current: Int, total: Int) {
        tvImageIndicator.text = "$current / $total"
    }

    // ─────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
    }
}