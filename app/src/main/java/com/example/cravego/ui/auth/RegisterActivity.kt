package com.example.cravego.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.local.UserEntity
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.databinding.ActivityRegisterBinding
import com.example.cravego.util.PasswordUtils
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var repository: CraveGoRepository

    private val campusAreas = arrayOf(
        "Main Campus Area",
        "North Quad Campus",
        "South Campus Plaza",
        "Engineering & Science Hub",
        "Medical & Health Complex",
        "Off-Campus City Center"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            campusAreas
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCampusArea.adapter = spinnerAdapter

        binding.btnRegister.setOnClickListener {
            performRegistration()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun performRegistration() {
        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val email = binding.etEmail.text?.toString()?.trim() ?: ""
        val password = binding.etPassword.text?.toString()?.trim() ?: ""
        val confirmPassword = binding.etConfirmPassword.text?.toString()?.trim() ?: ""
        val phone = binding.etPhone.text?.toString()?.trim() ?: ""
        val selectedArea = binding.spinnerCampusArea.selectedItem.toString()
        val acceptedTerms = binding.cbTerms.isChecked

        if (fullName.isEmpty()) {
            binding.etFullName.error = "Full Name is required"
            binding.etFullName.requestFocus()
            return
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email address"
            binding.etEmail.requestFocus()
            return
        }

        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            binding.etPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords do not match"
            binding.etConfirmPassword.requestFocus()
            return
        }

        if (phone.isEmpty()) {
            binding.etPhone.error = "Phone number is required"
            binding.etPhone.requestFocus()
            return
        }

        if (!acceptedTerms) {
            Toast.makeText(this, "Please accept the Terms and Conditions to proceed", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                Toast.makeText(this@RegisterActivity, "Email is already registered!", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val newUser = UserEntity(
                fullName = fullName,
                email = email,
                passwordHash = PasswordUtils.hashPassword(password),
                phoneNumber = phone,
                preferredArea = selectedArea
            )

            val userId = repository.registerUser(newUser)
            if (userId > 0) {
                Toast.makeText(this@RegisterActivity, "Account registered successfully! Please log in.", Toast.LENGTH_LONG).show()
                val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this@RegisterActivity, "Failed to register. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
