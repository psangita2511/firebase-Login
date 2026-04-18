package com.example.firebaselogin.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firebaselogin.R
import com.example.firebaselogin.databinding.ActivityLoginBinding
import com.example.firebaselogin.utils.FirebaseAuthHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authHelper = FirebaseAuthHelper()
    private lateinit var googleSignInClient: GoogleSignInClient

    // Google Sign-In Result Launcher (modern approach - deprecated onActivityResult replace karyu)
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let { token ->
                    firebaseAuthWithGoogle(token)
                } ?: showError("Google Sign-In failed: No token")
            } catch (e: ApiException) {
                showError("Google Sign-In failed: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        setupClickListeners()
    }

    private fun setupGoogleSignIn() {
        // Google Sign-In configure karo
        // NOTE: R.string.default_web_client_id Firebase console mathi aave che google-services.json add karya pachi
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        // Email Login
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                loginWithEmail(email, password)
            }
        }

        // Google Sign-In
        binding.btnGoogleSignIn.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }

        // Forgot Password
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                showError("Please enter email first")
                return@setOnClickListener
            }
            sendPasswordReset(email)
        }

        // Navigate to Register
        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmail.error = getString(R.string.error_email_empty)
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.error_email_invalid)
            return false
        }
        if (password.isEmpty()) {
            binding.etPassword.error = getString(R.string.error_password_empty)
            return false
        }
        if (password.length < 6) {
            binding.etPassword.error = getString(R.string.error_password_short)
            return false
        }
        return true
    }

    private fun loginWithEmail(email: String, password: String) {
        showLoading(true)
        lifecycleScope.launch {
            val result = authHelper.loginWithEmail(email, password)
            showLoading(false)
            result.fold(
                onSuccess = { navigateToHome() },
                onFailure = { showError(it.message ?: getString(R.string.error_login_failed)) }
            )
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        showLoading(true)
        lifecycleScope.launch {
            val result = authHelper.loginWithGoogle(idToken)
            showLoading(false)
            result.fold(
                onSuccess = { navigateToHome() },
                onFailure = { showError(it.message ?: getString(R.string.error_login_failed)) }
            )
        }
    }

    private fun sendPasswordReset(email: String) {
        lifecycleScope.launch {
            val result = authHelper.sendPasswordResetEmail(email)
            result.fold(
                onSuccess = { Toast.makeText(this@LoginActivity, getString(R.string.success_reset_email), Toast.LENGTH_LONG).show() },
                onFailure = { showError(it.message ?: "Failed to send reset email") }
            )
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finishAffinity() // Back stack clear karo
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.btnGoogleSignIn.isEnabled = !show
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
