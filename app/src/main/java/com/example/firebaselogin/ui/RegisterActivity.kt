package com.example.firebaselogin.ui

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.firebaselogin.R
import com.example.firebaselogin.databinding.ActivityRegisterBinding
import com.example.firebaselogin.utils.FirebaseAuthHelper
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authHelper = FirebaseAuthHelper()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (validateInputs(name, email, password, confirmPassword)) {
                registerUser(email, password)
            }
        }

        binding.tvSignIn.setOnClickListener {
            finish() // Back to Login
        }
    }

    private fun validateInputs(name: String, email: String, password: String, confirm: String): Boolean {
        if (name.isEmpty()) {
            binding.etName.error = getString(R.string.error_name_empty)
            return false
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.error_email_invalid)
            return false
        }
        if (password.length < 6) {
            binding.etPassword.error = getString(R.string.error_password_short)
            return false
        }
        if (password != confirm) {
            binding.etConfirmPassword.error = getString(R.string.error_passwords_not_match)
            return false
        }
        return true
    }

    private fun registerUser(email: String, password: String) {
        lifecycleScope.launch {
            val result = authHelper.registerWithEmail(email, password)
            result.fold(
                onSuccess = {
                    Toast.makeText(
                        this@RegisterActivity,
                        getString(R.string.success_register),
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this@RegisterActivity, HomeActivity::class.java))
                    finishAffinity()
                },
                onFailure = {
                    Toast.makeText(this@RegisterActivity, it.message, Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}
