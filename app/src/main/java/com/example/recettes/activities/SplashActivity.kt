package com.example.recettes.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.recettes.R
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.recettes.utils.SessionManager

class SplashActivity : AppCompatActivity() {

    // ─────────────────────────────────────────────
    // Vues
    // ─────────────────────────────────────────────

    private lateinit var layoutContent: LinearLayout
    private lateinit var imgLogo: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvTagline: TextView

    // ─────────────────────────────────────────────
    // Utilitaires
    // ─────────────────────────────────────────────

    private lateinit var sessionManager: SessionManager
    private val handler = Handler(Looper.getMainLooper())

    // Durée totale du splash en millisecondes
    private val SPLASH_DURATION = 2500L

    // ─────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Masquer la barre de navigation système
        hideSystemUI()

        // Initialiser les composants
        initViews()
        initSession()

        // Lancer les animations
        startAnimations()

        // Planifier la redirection
        scheduleRedirection()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Nettoyer le handler pour éviter les fuites mémoire
        handler.removeCallbacksAndMessages(null)
    }

    // ─────────────────────────────────────────────
    // Initialisation
    // ─────────────────────────────────────────────

    private fun initViews() {
        layoutContent = findViewById(R.id.layoutSplashContent)
        imgLogo       = findViewById(R.id.imgSplashLogo)
        tvTitle       = findViewById(R.id.tvSplashTitle)
        tvTagline     = findViewById(R.id.tvSplashTagline)

        // Masquer initialement pour l'animation
        layoutContent.alpha = 0f
    }

    private fun initSession() {
        sessionManager = SessionManager(this)
    }

    // ─────────────────────────────────────────────
    // Animations
    // ─────────────────────────────────────────────

    private fun startAnimations() {

        // ── Animation du logo (zoom + fade in) ───
        val logoScaleAnim = ScaleAnimation(
            0.3f, 1.0f,
            0.3f, 1.0f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 700
            interpolator = AccelerateDecelerateInterpolator()
            fillAfter = true
        }

        val logoFadeAnim = AlphaAnimation(0f, 1f).apply {
            duration = 700
            fillAfter = true
        }

        val logoAnimSet = AnimationSet(true).apply {
            addAnimation(logoScaleAnim)
            addAnimation(logoFadeAnim)
            fillAfter = true
        }

        // ── Animation du conteneur principal ─────
        layoutContent.animate()
            .alpha(1f)
            .setDuration(800)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        imgLogo.startAnimation(logoAnimSet)

        // ── Animation du titre (glisse vers le haut) ─
        handler.postDelayed({
            animateTextSlideUp(tvTitle, 0)
            animateTextSlideUp(tvTagline, 200)
        }, 400)
    }

    /**
     * Anime un TextView avec un effet de glissement vers le haut + fade in.
     * @param view La vue à animer
     * @param startDelay Délai avant le début de l'animation en ms
     */
    private fun animateTextSlideUp(view: View, startDelay: Long) {
        val slideAnim = TranslateAnimation(
            0f, 0f,
            40f, 0f
        ).apply {
            duration = 600
            this.startOffset = startDelay
            interpolator = AccelerateDecelerateInterpolator()
            fillAfter = true
        }

        val fadeAnim = AlphaAnimation(0f, 1f).apply {
            duration = 600
            this.startOffset = startDelay
            fillAfter = true
        }

        val animSet = AnimationSet(false).apply {
            addAnimation(slideAnim)
            addAnimation(fadeAnim)
            fillAfter = true
        }

        view.startAnimation(animSet)
    }

    // ─────────────────────────────────────────────
    // Redirection
    // ─────────────────────────────────────────────

    private fun scheduleRedirection() {
        handler.postDelayed({
            navigateToNextScreen()
        }, SPLASH_DURATION)
    }

    /**
     * Vérifie la session et redirige vers l'écran approprié.
     * - Si connecté → HomeActivity
     * - Sinon       → LoginActivity
     */
    private fun navigateToNextScreen() {
        val destination = if (sessionManager.isLoggedIn()) {
            HomeActivity::class.java
        } else {
            LoginActivity::class.java
        }

        val intent = Intent(this, destination).apply {
            // Empêche de revenir au splash avec le bouton Retour
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)

        // Animation de transition vers l'écran suivant
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        finish()
    }

    // ─────────────────────────────────────────────
    // UI système
    // ─────────────────────────────────────────────

    /**
     * Masque la barre de statut et la barre de navigation
     * pour un affichage plein écran du splash.
     */
    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
    }
}