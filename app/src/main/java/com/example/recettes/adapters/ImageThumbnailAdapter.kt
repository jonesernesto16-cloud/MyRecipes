package com.example.recettes.adapters

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.R
import com.example.recettes.models.RecipeImage
import com.example.recettes.utils.ImageUtils

/**
 * Adaptateur pour la liste horizontale de miniatures dans AddRecipeActivity.
 * Permet de visualiser, marquer comme cover et supprimer des images.
 */
class ImageThumbnailAdapter(
    private val context: Context,
    private val imageList: MutableList<RecipeImage>,
    private val onRemoveClick: (Int) -> Unit,
    private val onCoverClick: (Int) -> Unit
) : RecyclerView.Adapter<ImageThumbnailAdapter.ThumbnailViewHolder>() {

    inner class ThumbnailViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgThumbnail:  ImageView      = itemView.findViewById(R.id.imgThumbnail)
        val btnRemove:     RelativeLayout = itemView.findViewById(R.id.btnRemoveImage)
        val tvCoverBadge:  TextView       = itemView.findViewById(R.id.tvCoverBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThumbnailViewHolder {
        val view = LayoutInflater.from(context).inflate(
            R.layout.item_image_thumbnail,
            parent,
            false
        )
        return ThumbnailViewHolder(view)
    }

    override fun onBindViewHolder(holder: ThumbnailViewHolder, position: Int) {
        val image = imageList[position]

        // Charger la miniature
        val bitmap: Bitmap? = ImageUtils.loadBitmapFromPath(image.imagePath)
        if (bitmap != null) {
            holder.imgThumbnail.setImageBitmap(bitmap)
        } else {
            holder.imgThumbnail.setImageResource(R.drawable.ic_recipe_placeholder)
        }

        // Afficher le badge cover
        holder.tvCoverBadge.visibility = if (image.isCover) View.VISIBLE else View.GONE

        // Bouton supprimer
        holder.btnRemove.setOnClickListener {
            onRemoveClick(position)
        }

        // Appui long pour définir comme cover
        holder.imgThumbnail.setOnLongClickListener {
            onCoverClick(position)
            true
        }
    }

    override fun getItemCount(): Int = imageList.size

    // ─────────────────────────────────────────────────
    // Méthodes de mise à jour
    // ─────────────────────────────────────────────────

    fun removeItem(position: Int) {
        imageList.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, imageList.size)

        // Si la liste n'est pas vide, s'assurer qu'il y a un cover
        if (imageList.isNotEmpty() && imageList.none { it.isCover }) {
            val first = imageList[0].copy(isCover = true)
            imageList[0] = first
            notifyItemChanged(0)
        }
    }

    fun setCover(position: Int) {
        // Retirer l'ancien cover
        imageList.forEachIndexed { index, image ->
            if (image.isCover) {
                imageList[index] = image.copy(isCover = false)
                notifyItemChanged(index)
            }
        }
        // Appliquer le nouveau cover
        imageList[position] = imageList[position].copy(isCover = true)
        notifyItemChanged(position)
    }

    fun getImages(): List<RecipeImage> = imageList.toList()
}