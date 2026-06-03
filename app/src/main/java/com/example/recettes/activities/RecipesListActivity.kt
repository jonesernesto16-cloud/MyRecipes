package com.example.recettes.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.recettes.R

import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.adapters.RecipeAdapter
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.models.Recipe

class RecipesListActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var fabAddRecipe: RelativeLayout
    private lateinit var btnBack: ImageView

    // ─────────────────────────────────────────────
    // Données
    // ─────────────────────────────────────────────

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: RecipeAdapter
    private var recipeList: MutableList<Recipe> = mutableListOf()

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipes_list)

        initComponents()
        initRecyclerView()
        initListeners()
        loadRecipes()
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir la liste au retour d'AddRecipeActivity
        loadRecipes()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        recyclerView     = findViewById(R.id.recyclerViewRecipes)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        fabAddRecipe     = findViewById(R.id.fabAddRecipe)
        btnBack          = findViewById(R.id.btnBack)

        dbHelper = DatabaseHelper(this)
    }

    private fun initRecyclerView() {
        adapter = RecipeAdapter(
            context         = this,
            recipeList      = recipeList,
            onItemClick     = { recipe -> navigateToDetail(recipe) },
            onItemLongClick = { recipe, position -> showDeleteDialog(recipe, position) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun initListeners() {

        btnBack.setOnClickListener {
            onBackPressed()
        }

        fabAddRecipe.setOnClickListener {
            navigateToAddRecipe()
        }
    }

    // ─────────────────────────────────────────────
    // Chargement des données
    // ─────────────────────────────────────────────

    private fun loadRecipes() {
        recipeList = dbHelper.getAllRecipes().toMutableList()
        adapter.updateList(recipeList)
        toggleEmptyState()
    }

    private fun toggleEmptyState() {
        if (recipeList.isEmpty()) {
            recyclerView.visibility     = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility     = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }

    // ─────────────────────────────────────────────
    // Suppression
    // ─────────────────────────────────────────────

    private fun showDeleteDialog(recipe: Recipe, position: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_dialog_title))
            .setMessage(getString(R.string.delete_dialog_message))
            .setPositiveButton(getString(R.string.delete_confirm)) { _, _ ->
                deleteRecipe(recipe, position)
            }
            .setNegativeButton(getString(R.string.delete_cancel), null)
            .show()
    }

    private fun deleteRecipe(recipe: Recipe, position: Int) {
        val deleted = dbHelper.deleteRecipe(recipe.id)
        if (deleted) {
            adapter.removeItem(position)
            toggleEmptyState()
            Toast.makeText(
                this,
                getString(R.string.delete_success),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ─────────────────────────────────────────────
    // Navigation
    // ─────────────────────────────────────────────

    private fun navigateToDetail(recipe: Recipe) {
        val intent = Intent(this, RecipeDetailActivity::class.java).apply {
            putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.id)
        }
        startActivity(intent)
        overridePendingTransition(
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
    }

    private fun navigateToAddRecipe() {
        startActivity(Intent(this, AddRecipeActivity::class.java))
        overridePendingTransition(
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
    }
}