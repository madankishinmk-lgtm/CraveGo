package com.example.cravego.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityLoginBinding
import com.example.cravego.ui.main.MainActivity
import com.example.cravego.util.PasswordUtils
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        binding.btnLogin.setOnClickListener {
            performLogin()
        }

        binding.tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""

        if (email.isEmpty()) {
            binding.etEmail.error = "Please enter your email"
            binding.etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Please enter your password"
            binding.etPassword.requestFocus()
            return
        }

        lifecycleScope.launch {
            val user = repository.getUserByEmail(email)
            if (user == null) {
                Toast.makeText(this@LoginActivity, "User not found. Please register first.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            if (PasswordUtils.verifyPassword(password, user.passwordHash)) {
                sessionManager.saveSession(
                    userId = user.userId,
                    fullName = user.fullName,
                    email = user.email,
                    phone = user.phoneNumber,
                    area = user.preferredArea
                )
                Toast.makeText(this@LoginActivity, "Welcome back, ${user.fullName}!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this@LoginActivity, "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
