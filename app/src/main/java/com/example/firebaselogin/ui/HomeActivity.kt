package com.example.firebaselogin.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.firebaselogin.databinding.ActivityHomeBinding
import com.example.firebaselogin.utils.FirebaseAuthHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val authHelper = FirebaseAuthHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        displayUserInfo()
        setupLogout()
    }

    private fun displayUserInfo() {
        val user = authHelper.getCurrentUser()
        user?.let {
            // Email display karo
            val email = it.email ?: "Unknown"
            binding.tvUserEmail.text = email
            binding.tvUserEmailCard.text = email

            // Name display karo (Google se aave to display name milse)
            val name = it.displayName ?: email.substringBefore("@").replaceFirstChar { c -> c.uppercase() }
            binding.tvUserName.text = name
            binding.tvWelcome.text = "Hi, ${name.substringBefore(" ")} 👋"

            // Initial for avatar
            binding.tvUserInitial.text = name.firstOrNull()?.uppercase() ?: "U"

            // Provider badge
            val provider = if (it.providerData.any { p -> p.providerId == "google.com" }) {
                "🔵 Google Login"
            } else {
                "📧 Email Login"
            }
            binding.tvProvider.text = provider
        }
    }

    private fun setupLogout() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun performLogout() {
        // Firebase logout
        authHelper.logout()

        // Google sign out (agar google se login hoya hoy to)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        GoogleSignIn.getClient(this, gso).signOut()

        // Login screen pe jao
        startActivity(Intent(this, LoginActivity::class.java))
        finishAffinity()
    }
}
