package com.mpruy.spotnugas

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mpruy.spotnugas.databinding.ActivityLoginBinding


class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        const val PREF_NAME = "SpotNugasPrefs"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_USERNAME = "username"
        const val KEY_CAMPUS = "campus"
        const val EXTRA_USERNAME = "extra_username"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        // Cek sesi login (Auto-Login jika sudah tersimpan di SharedPreferences)
        if (sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)) {
            val savedUsername = sharedPreferences.getString(KEY_USERNAME, "Teman Nugas") ?: "Teman Nugas"
            navigateToMain(savedUsername)
            return
        }

        setupAction()
    }

    private fun setupAction() {
        binding.btnLogin.setOnClickListener {
            val username = binding.edtUsername.text.toString().trim()
            val campus = binding.edtCampus.text.toString().trim()

            // Validasi Input
            if (username.isEmpty()) {
                binding.tilUsername.error = "Nama / Username wajib diisi!"
                binding.edtUsername.requestFocus()
                return@setOnClickListener
            } else {
                binding.tilUsername.error = null
            }

            // Simpan ke SharedPreferences
            val editor = sharedPreferences.edit()
            editor.putBoolean(KEY_IS_LOGGED_IN, true)
            editor.putString(KEY_USERNAME, username)
            editor.putString(KEY_CAMPUS, if (campus.isNotEmpty()) campus else "Mahasiswa")
            editor.apply()

            Toast.makeText(this, "Selamat datang, $username!", Toast.LENGTH_SHORT).show()
            navigateToMain(username)
        }
    }

    private fun navigateToMain(username: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_USERNAME, username)
        }
        startActivity(intent)
        finish() // Hapus LoginActivity dari backstack
    }
}