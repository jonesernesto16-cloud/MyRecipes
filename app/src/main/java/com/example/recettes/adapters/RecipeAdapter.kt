package com.example.recettes.adapters

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.R
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.models.Recipe
import com.example.recettes.utils.ImageUtils

class RecipeAdapter(
    private val context: Context,
    private var recipeList: MutableList<Recipe>,
    private val onItemClick: (Recipe) -> Unit,
    private val onItemLongClick: (Recipe, Int) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    private val dbHelper = DatabaseHelper(context)

    // ─────────────────────────────────────────────
    // ViewHolder
    // ─────────────────────────────────────────────

    inner class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgRecipe:     ImageView = itemView.findViewById(R.id.imgRecipe)
        val tvName:        TextView  = itemView.findViewById(R.id.tvRecipeName)
        val tvPrepTime:    TextView  = itemView.findViewById(R.id.tvRecipePrepTime)
        val tvDifficulty:  TextView  = itemView.findViewById(R.id.tvRecipeDifficulty)
    }

    // ─────────────────────────────────────────────
    // Cycle de vie
    // ─────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(context).inflate(
            R.layout.item_recipe,
            parent,
            false
        )
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipeList[position]

        holder.tvName.text     = recipe.name
        holder.tvPrepTime.text = recipe.prepTime

        // Charger l'image de couverture depuis SQLite
        loadCoverImage(holder.imgRecipe, recipe.id)

        // Badge de difficulté
        applyDifficultyBadge(holder.tvDifficulty, recipe.difficulty)

        holder.itemView.setOnClickListener { onItemClick(recipe) }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(recipe, position)
            true
        }
    }

    override fun getItemCount(): Int = recipeList.size

    // ─────────────────────────────────────────────
    // Chargement de l'image de couverture
    // ─────────────────────────────────────────────

    private fun loadCoverImage(imageView: ImageView, recipeId: Int) {
        val coverImage = dbHelper.getCoverImage(recipeId)

        if (coverImage != null) {
            val bitmap: Bitmap? = ImageUtils.loadBitmapFromPath(coverImage.imagePath)
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap)
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                return
            }
        }

        // Fallback : placeholder
        imageView.setImageResource(R.drawable.ic_recipe_placeholder)
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
    }

    // ─────────────────────────────────────────────
    // Badge de difficulté
    // ─────────────────────────────────────────────

    private fun applyDifficultyBadge(textView: TextView, difficulty: String) {
        textView.text = difficulty

        when (difficulty.lowercase()) {
            "facile" -> {
                textView.setBackgroundResource(R.drawable.bg_difficulty_easy)
                textView.setTextColor(
                    context.resources.getColor(R.color.difficulty_easy, null)
                )
            }
            "moyen" -> {
                textView.setBackgroundResource(R.drawable.bg_difficulty_medium)
                textView.setTextColor(
                    context.resources.getColor(R.color.difficulty_medium, null)
                )
            }
            "difficile" -> {
                textView.setBackgroundResource(R.drawable.bg_difficulty_hard)
                textView.setTextColor(
                    context.resources.getColor(R.color.difficulty_hard, null)
                )
            }
            else -> {
                textView.setBackgroundResource(R.drawable.bg_difficulty_medium)
                textView.setTextColor(
                    context.resources.getColor(R.color.difficulty_medium, null)
                )
            }
        }
    }

    // ─────────────────────────────────────────────
    // Mise à jour des données
    // ─────────────────────────────────────────────

    fun removeItem(position: Int) {
        recipeList.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, recipeList.size)
    }

    fun updateList(newList: MutableList<Recipe>) {
        recipeList = newList
        notifyDataSetChanged()
    }
}