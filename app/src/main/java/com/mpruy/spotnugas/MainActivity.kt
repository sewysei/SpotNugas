package com.mpruy.spotnugas

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.mpruy.project_uas_nmp.adapter.MainViewPagerAdapter
import com.mpruy.spotnugas.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sharedPreferences = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE)

        setupGreeting()
        setupViewPagerWithBottomNav()
        setupLogoutAction()
    }
    private fun setupGreeting() {
        val username = sharedPreferences.getString(LoginActivity.KEY_USERNAME, "Teman Nugas") ?: "Teman Nugas"
        binding.tvUserGreeting.text = "Halo, $username! ☕"
    }

    private fun setupViewPagerWithBottomNav() {
        val adapter = MainViewPagerAdapter(this)
        binding.viewPager.adapter = adapter

        binding.viewPager.offscreenPageLimit = 2

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val targetItemId = when (position) {
                    0 -> R.id.menu_explore
                    1 -> R.id.menu_add
                    2 -> R.id.menu_favorite
                    else -> R.id.menu_explore
                }
                if (binding.bottomNavigation.selectedItemId != targetItemId) {
                    binding.bottomNavigation.selectedItemId = targetItemId
                }
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_explore -> {
                    binding.viewPager.currentItem = 0
                    true
                }
                R.id.menu_add -> {
                    binding.viewPager.currentItem = 1
                    true
                }
                R.id.menu_favorite -> {
                    binding.viewPager.currentItem = 2
                    true
                }
                else -> false
            }
        }
    }

    private fun setupLogoutAction() {
        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Keluar Akun")
                .setMessage("Apakah kamu yakin ingin keluar dari SpotNugas?")
                .setPositiveButton("Ya, Keluar") { _, _ ->
                    // Hapus data sesi SharedPreferences
                    val editor = sharedPreferences.edit()
                    editor.clear()
                    editor.apply()

                    Toast.makeText(this, "Berhasil keluar.", Toast.LENGTH_SHORT).show()

                    // Navigasi Explicit Intent ke LoginActivity dan tutup MainActivity
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}