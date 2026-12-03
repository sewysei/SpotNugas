package com.mpruy.spotnugas

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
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
        binding.tvUserGreeting.text = "Halo, $username!"
    }

    private fun setupViewPagerWithBottomNav() {
        val fragments: ArrayList<Fragment> = ArrayList()
        fragments.add(ExploreFragment())
        fragments.add(AddSpotFragment())
        fragments.add(FavoriteFragment())
        binding.viewPager.adapter = MainViewPagerAdapter(this, fragments)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavigation.selectedItemId = binding.bottomNavigation.menu.getItem(position).itemId
            }
        })

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            binding.viewPager.currentItem = when (item.itemId) {
                R.id.menu_explore -> 0
                R.id.menu_add -> 1
                R.id.menu_favorite -> 2
                else -> 0
            }
            true
        }
    }

    private fun setupLogoutAction() {
        binding.btnLogout.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Keluar dari SpotNugas")
            builder.setMessage("Apakah kamu yakin ingin keluar dari SpotNugas?")
            builder.setPositiveButton("Ya, Keluar") { dialog, _ ->
                val editor = sharedPreferences.edit()
                editor.putBoolean(LoginActivity.KEY_IS_LOGGED_IN, false)
                editor.putString(LoginActivity.KEY_USERNAME, "")
                editor.putString(LoginActivity.KEY_CAMPUS, "")
                editor.apply()
                dialog.dismiss()
                Toast.makeText(this, "Berhasil keluar.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            builder.setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            builder.create().show()
        }
    }
}
