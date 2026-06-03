package com.example.recettes.adapters

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.R
import com.example.recettes.models.RecipeImage
import com.example.recettes.utils.ImageUtils

/**
 * Adaptateur pour le carousel d'images dans RecipeDetailActivity.
 * Affiche les images en plein format avec chargement depuis le stockage local.
 */
class ImageSliderAdapter(
    private val context: Context,
    private val imageList: List<RecipeImage>
) : RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder>() {

    inner class SliderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgSlide: ImageView = itemView.findViewById(R.id.imgSlide)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val view = LayoutInflater.from(context).inflate(
            R.layout.item_image_slider,
            parent,
            false
        )
        return SliderViewHolder(view)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        val recipeImage = imageList[position]

        val bitmap: Bitmap? = ImageUtils.loadBitmapFromPath(recipeImage.imagePath)

        if (bitmap != null) {
            holder.imgSlide.setImageBitmap(bitmap)
        } else {
            holder.imgSlide.setImageResource(R.drawable.ic_recipe_placeholder)
        }
    }

    override fun getItemCount(): Int = imageList.size
}