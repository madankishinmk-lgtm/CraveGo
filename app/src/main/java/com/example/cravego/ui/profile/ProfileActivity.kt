package com.example.cravego.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cravego.data.repository.CraveGoRepository
import com.example.cravego.data.session.SessionManager
import com.example.cravego.databinding.ActivityProfileBinding
import com.example.cravego.ui.auth.LoginActivity
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var repository: CraveGoRepository
    private lateinit var sessionManager: SessionManager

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
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CraveGoRepository(this)
        sessionManager = SessionManager(this)

        setupUI()
        loadUserData()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            campusAreas
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCampusArea.adapter = spinnerAdapter

        binding.btnSaveProfile.setOnClickListener {
            saveProfileChanges()
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            val user = repository.getUserById(sessionManager.getUserId())
            if (user != null) {
                binding.tvProfileName.text = user.fullName
                binding.tvProfileEmail.text = user.email
                binding.etFullName.setText(user.fullName)
                binding.etPhone.setText(user.phoneNumber)

                val areaIndex = campusAreas.indexOf(user.preferredArea)
                if (areaIndex != -1) {
                    binding.spinnerCampusArea.setSelection(areaIndex)
                }
            } else {
                binding.tvProfileName.text = sessionManager.getFullName()
                binding.tvProfileEmail.text = sessionManager.getEmail()
                binding.etFullName.setText(sessionManager.getFullName())
                binding.etPhone.setText(sessionManager.getPhone())
            }
        }
    }

    private fun saveProfileChanges() {
        val newFullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val newPhone = binding.etPhone.text?.toString()?.trim() ?: ""
        val newArea = binding.spinnerCampusArea.selectedItem.toString()

        if (newFullName.isEmpty()) {
            binding.etFullName.error = "Full Name is required"
            binding.etFullName.requestFocus()
            return
        }

        if (newPhone.isEmpty()) {
            binding.etPhone.error = "Phone number is required"
            binding.etPhone.requestFocus()
            return
        }

        lifecycleScope.launch {
            val currentUser = repository.getUserById(sessionManager.getUserId())
            if (currentUser != null) {
                val updatedUser = currentUser.copy(
                    fullName = newFullName,
                    phoneNumber = newPhone,
                    preferredArea = newArea
                )
                repository.updateUser(updatedUser)
                sessionManager.updateProfile(newFullName, newPhone, newArea)

                binding.tvProfileName.text = newFullName
                Toast.makeText(this@ProfileActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
