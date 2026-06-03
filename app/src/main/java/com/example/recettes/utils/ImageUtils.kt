package com.example.recettes.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utilitaire pour la gestion des images.
 * Gère la copie, compression, redimensionnement
 * et suppression des fichiers image.
 */
object ImageUtils {

    private const val IMAGE_QUALITY   = 85
    private const val MAX_WIDTH       = 1200
    private const val MAX_HEIGHT      = 1200
    private const val IMAGES_DIR_NAME = "RecipeImages"

    // ─────────────────────────────────────────────────
    // Copier une image vers le stockage de l'app
    // ─────────────────────────────────────────────────

    /**
     * Copie une image depuis son URI vers le dossier privé de l'app.
     * Compresse et redimensionne automatiquement.
     *
     * @param context    Contexte Android
     * @param sourceUri  URI de l'image source
     * @return           Chemin absolu du fichier copié, ou null si erreur
     */
    fun copyImageToAppStorage(context: Context, sourceUri: Uri): String? {
        return try {
            val destDir = getImagesDirectory(context)
            if (!destDir.exists()) destDir.mkdirs()

            val fileName = generateFileName()
            val destFile = File(destDir, fileName)

            val inputStream    = context.contentResolver.openInputStream(sourceUri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (originalBitmap == null) return null

            val resizedBitmap = resizeBitmap(originalBitmap, MAX_WIDTH, MAX_HEIGHT)

            val outputStream = FileOutputStream(destFile)
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, IMAGE_QUALITY, outputStream)
            outputStream.flush()
            outputStream.close()

            if (resizedBitmap != originalBitmap) {
                originalBitmap.recycle()
            }
            resizedBitmap.recycle()

            destFile.absolutePath

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ─────────────────────────────────────────────────
    // Charger un Bitmap depuis un chemin
    // ─────────────────────────────────────────────────

    /**
     * Charge un Bitmap depuis un chemin de fichier local.
     * @return Bitmap ou null si le fichier n'existe pas
     */
    fun loadBitmapFromPath(imagePath: String): Bitmap? {
        return try {
            val file = File(imagePath)
            if (!file.exists()) return null

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = false
            }
            BitmapFactory.decodeFile(imagePath, options)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // ─────────────────────────────────────────────────
    // Supprimer un fichier image
    // ─────────────────────────────────────────────────

    /**
     * Supprime un fichier image du stockage.
     * @return true si suppression réussie
     */
    fun deleteImageFile(imagePath: String): Boolean {
        return try {
            val file = File(imagePath)
            if (file.exists()) file.delete() else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ─────────────────────────────────────────────────
    // Créer un fichier temporaire pour la caméra
    // ─────────────────────────────────────────────────

    /**
     * Crée un fichier temporaire pour recevoir la photo de la caméra.
     */
    fun createTempImageFile(context: Context): File {
        val dir      = getImagesDirectory(context)
        if (!dir.exists()) dir.mkdirs()
        val fileName = generateFileName()
        return File(dir, fileName)
    }

    // ─────────────────────────────────────────────────
    // Dossier de stockage
    // ─────────────────────────────────────────────────

    /**
     * Retourne le dossier privé de stockage des images.
     */
    fun getImagesDirectory(context: Context): File {
        return File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            IMAGES_DIR_NAME
        )
    }

    // ─────────────────────────────────────────────────
    // Utilitaires privés
    // ─────────────────────────────────────────────────

    private fun generateFileName(): String {
        val timestamp = SimpleDateFormat(
            "yyyyMMdd_HHmmss_SSS",
            Locale.getDefault()
        ).format(Date())
        return "recipe_$timestamp.jpg"
    }

    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width  = bitmap.width
        val height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) return bitmap

        val ratioWidth  = maxWidth.toFloat()  / width
        val ratioHeight = maxHeight.toFloat() / height
        val ratio       = minOf(ratioWidth, ratioHeight)

        val newWidth  = (width  * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}