package com.example.recettes.activities

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recettes.R
import com.example.recettes.adapters.ImageThumbnailAdapter
import com.example.recettes.database.DatabaseHelper
import com.example.recettes.models.Recipe
import com.example.recettes.models.RecipeImage
import com.example.recettes.utils.ImageUtils
import java.io.File

class AddRecipeActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Constantes
    // ─────────────────────────────────────────────

    companion object {
        private const val REQUEST_GALLERY         = 1001
        private const val REQUEST_CAMERA          = 1002
        private const val REQUEST_PERMISSION_READ = 2001
        private const val REQUEST_PERMISSION_CAM  = 2002
        private const val MAX_IMAGES              = 5
    }

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var btnBack:             ImageView
    private lateinit var etName:              EditText
    private lateinit var etPrepTime:          EditText
    private lateinit var etIngredients:       EditText
    private lateinit var etInstructions:      EditText
    private lateinit var btnSave:             Button
    private lateinit var tvError:             TextView
    private lateinit var btnDifficultyEasy:   TextView
    private lateinit var btnDifficultyMedium: TextView
    private lateinit var btnDifficultyHard:   TextView
    private lateinit var btnAddImage:         RelativeLayout
    private lateinit var recyclerThumbnails:  RecyclerView
    private lateinit var tvImageCount:        TextView

    // ─────────────────────────────────────────────
    // Données
    // ─────────────────────────────────────────────

    private lateinit var dbHelper:            DatabaseHelper
    private lateinit var thumbnailAdapter:    ImageThumbnailAdapter
    private var selectedDifficulty:           String = ""
    private var cameraImageFile:              File?  = null
    private val localImages:                  MutableList<RecipeImage> = mutableListOf()

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_recipe)

        initComponents()
        initThumbnailRecycler()
        initListeners()
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initComponents() {
        btnBack              = findViewById(R.id.btnAddBack)
        etName               = findViewById(R.id.etAddName)
        etPrepTime           = findViewById(R.id.etAddPrepTime)
        etIngredients        = findViewById(R.id.etAddIngredients)
        etInstructions       = findViewById(R.id.etAddInstructions)
        btnSave              = findViewById(R.id.btnSaveRecipe)
        tvError              = findViewById(R.id.tvAddError)
        btnDifficultyEasy    = findViewById(R.id.btnDifficultyEasy)
        btnDifficultyMedium  = findViewById(R.id.btnDifficultyMedium)
        btnDifficultyHard    = findViewById(R.id.btnDifficultyHard)
        btnAddImage          = findViewById(R.id.btnAddImage)
        recyclerThumbnails   = findViewById(R.id.recyclerViewThumbnails)
        tvImageCount         = findViewById(R.id.tvImageCount)

        dbHelper = DatabaseHelper(this)
    }

    private fun initThumbnailRecycler() {
        thumbnailAdapter = ImageThumbnailAdapter(
            context      = this,
            imageList    = localImages,
            onRemoveClick = { position -> removeImage(position) },
            onCoverClick  = { position -> setCoverImage(position) }
        )

        recyclerThumbnails.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        recyclerThumbnails.adapter = thumbnailAdapter
    }

    private fun initListeners() {

        btnBack.setOnClickListener { onBackPressed() }

        btnSave.setOnClickListener { attemptSaveRecipe() }

        btnAddImage.setOnClickListener { showImagePickerDialog() }

        btnDifficultyEasy.setOnClickListener {
            selectDifficulty(getString(R.string.difficulty_easy))
        }
        btnDifficultyMedium.setOnClickListener {
            selectDifficulty(getString(R.string.difficulty_medium))
        }
        btnDifficultyHard.setOnClickListener {
            selectDifficulty(getString(R.string.difficulty_hard))
        }
    }

    // ─────────────────────────────────────────────
    // Gestion des images
    // ─────────────────────────────────────────────

    private fun showImagePickerDialog() {
        if (localImages.size >= MAX_IMAGES) {
            Toast.makeText(
                this,
                "Maximum $MAX_IMAGES photos autorisées",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val options = arrayOf(
            "📷 Prendre une photo",
            "🖼️ Choisir depuis la galerie"
        )

        AlertDialog.Builder(this)
            .setTitle("Ajouter une photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> checkGalleryPermissionAndOpen()
                }
            }
            .show()
    }

    // ─── Permissions ──────────────────────────────

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_PERMISSION_CAM
            )
        }
    }

    private fun checkGalleryPermissionAndOpen() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openGallery()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(permission),
                REQUEST_PERMISSION_READ
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            REQUEST_PERMISSION_CAM -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera()
                } else {
                    Toast.makeText(
                        this,
                        "Permission caméra refusée",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            REQUEST_PERMISSION_READ -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openGallery()
                } else {
                    Toast.makeText(
                        this,
                        "Permission galerie refusée",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ─── Ouverture galerie / caméra ───────────────

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        startActivityForResult(intent, REQUEST_GALLERY)
    }

    private fun openCamera() {
        val tempFile = ImageUtils.createTempImageFile(this)
        cameraImageFile = tempFile

        val photoUri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            tempFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        }
        startActivityForResult(intent, REQUEST_CAMERA)
    }

    // ─── Résultat de la sélection ─────────────────

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_GALLERY -> {
                val uri = data?.data ?: return
                processSelectedImage(uri)
            }
            REQUEST_CAMERA -> {
                val file = cameraImageFile ?: return
                val uri  = Uri.fromFile(file)
                processSelectedImage(uri)
            }
        }
    }

    private fun processSelectedImage(uri: Uri) {
        val path = ImageUtils.copyImageToAppStorage(this, uri)

        if (path != null) {
            val isFirstImage = localImages.isEmpty()
            val newImage = RecipeImage(
                recipeId  = 0,
                imagePath = path,
                isCover   = isFirstImage,
                position  = localImages.size
            )
            localImages.add(newImage)
            thumbnailAdapter.notifyItemInserted(localImages.size - 1)
            updateImageUI()
        } else {
            Toast.makeText(
                this,
                "Erreur lors du chargement de l'image",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ─── Actions sur les images ───────────────────

    private fun removeImage(position: Int) {
        val image = localImages[position]
        ImageUtils.deleteImageFile(image.imagePath)
        thumbnailAdapter.removeItem(position)
        updateImageUI()
    }

    private fun setCoverImage(position: Int) {
        thumbnailAdapter.setCover(position)
        Toast.makeText(
            this,
            "Image définie comme photo principale",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateImageUI() {
        val count = localImages.size
        tvImageCount.text = "$count/$MAX_IMAGES"

        recyclerThumbnails.visibility = if (count > 0) View.VISIBLE else View.GONE
    }

    // ─────────────────────────────────────────────
    // Difficulté
    // ─────────────────────────────────────────────

    private fun selectDifficulty(difficulty: String) {
        selectedDifficulty = difficulty

        btnDifficultyEasy.alpha   = 0.4f
        btnDifficultyMedium.alpha = 0.4f
        btnDifficultyHard.alpha   = 0.4f

        when (difficulty) {
            getString(R.string.difficulty_easy)   -> btnDifficultyEasy.alpha   = 1.0f
            getString(R.string.difficulty_medium) -> btnDifficultyMedium.alpha = 1.0f
            getString(R.string.difficulty_hard)   -> btnDifficultyHard.alpha   = 1.0f
        }
    }

    // ─────────────────────────────────────────────
    // Sauvegarde
    // ─────────────────────────────────────────────

    private fun attemptSaveRecipe() {
        val name         = etName.text.toString().trim()
        val prepTime     = etPrepTime.text.toString().trim()
        val ingredients  = etIngredients.text.toString().trim()
        val instructions = etInstructions.text.toString().trim()

        hideError()

        if (!validateInputs(name, prepTime, ingredients, instructions)) return

        // 1. Sauvegarder la recette
        val newRecipe = Recipe(
            name         = name,
            prepTime     = prepTime,
            difficulty   = selectedDifficulty,
            ingredients  = ingredients,
            instructions = instructions
        )

        val recipeId = dbHelper.addRecipe(newRecipe)

        if (recipeId == -1L) {
            showError(getString(R.string.add_recipe_error_save))
            return
        }

        // 2. Sauvegarder les images liées à la recette
        val finalImages = thumbnailAdapter.getImages()
        finalImages.forEachIndexed { index, image ->
            val recipeImage = image.copy(
                recipeId = recipeId.toInt(),
                position = index
            )
            dbHelper.addImage(recipeImage)
        }

        Toast.makeText(
            this,
            getString(R.string.add_recipe_success),
            Toast.LENGTH_SHORT
        ).show()

        finish()
        overridePendingTransition(
            android.R.anim.slide_in_left,
            android.R.anim.slide_out_right
        )
    }

    // ─────────────────────────────────────────────
    // Validation
    // ─────────────────────────────────────────────

    private fun validateInputs(
        name: String,
        prepTime: String,
        ingredients: String,
        instructions: String
    ): Boolean {
        if (name.isEmpty() || prepTime.isEmpty() ||
            ingredients.isEmpty() || instructions.isEmpty()) {
            showError(getString(R.string.add_recipe_error_empty))
            return false
        }
        if (selectedDifficulty.isEmpty()) {
            showError("Veuillez sélectionner un niveau de difficulté")
            return false
        }
        return true
    }

    // ─────────────────────────────────────────────
    // Erreurs
    // ─────────────────────────────────────────────

    private fun showError(message: String) {
        tvError.text       = message
        tvError.visibility = View.VISIBLE
    }

    private fun hideError() {
        tvError.visibility = View.GONE
        tvError.text       = ""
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