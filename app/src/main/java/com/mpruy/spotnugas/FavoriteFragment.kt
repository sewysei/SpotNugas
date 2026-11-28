package com.mpruy.spotnugas

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request.Method
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentFavoriteBinding

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private lateinit var favoriteAdapter: SpotAdapter
    private val favoriteSpots = mutableListOf<Spot>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadFavoriteSpots()
    }

    override fun onResume() {
        super.onResume()
        // Muat ulang setiap kali pengguna berpindah ke tab Favorit
        loadFavoriteSpots()
    }

    private fun setupRecyclerView() {
        favoriteAdapter = SpotAdapter(
            favoriteSpots,
            onItemClick = { selectedSpot ->
                val intent = Intent(requireContext(), DetailSpotActivity::class.java).apply {
                    putExtra(DetailSpotActivity.EXTRA_SPOT, selectedSpot)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { spot, newStatus ->
                toggleFavoriteApi(spot.id, newStatus)
            }
        )

        binding.rvFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = favoriteAdapter
        }
    }

    /**
     * Memuat daftar spot favorit dari get_spots.php dengan parameter is_favorite = 1
     */
    private fun loadFavoriteSpots() {
        binding.progressBarFav.visibility = View.VISIBLE
        binding.layoutEmptyState.visibility = View.GONE

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.GET_SPOTS,
            Response.Listener { response ->
                binding.progressBarFav.visibility = View.GONE
                try {
                    val spotResponse = Gson().fromJson(response, SpotListResponse::class.java)
                    if (spotResponse.status == "success") {
                        favoriteSpots.clear()
                        favoriteSpots.addAll(spotResponse.data)
                        favoriteAdapter.updateData(favoriteSpots)

                        if (favoriteSpots.isEmpty()) {
                            binding.layoutEmptyState.visibility = View.VISIBLE
                        } else {
                            binding.layoutEmptyState.visibility = View.GONE
                        }
                    } else {
                        Toast.makeText(requireContext(), spotResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Gagal membaca data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.progressBarFav.visibility = View.GONE
                Toast.makeText(requireContext(), "Koneksi ke server gagal: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["is_favorite"] = "1"
                return params
            }
        }

        Volley.newRequestQueue(requireContext()).add(request)
    }

    /**
     * Menghapus atau menambah status favorit via API
     */
    private fun toggleFavoriteApi(spotId: Int, isFavorite: Int) {
        val request = object : StringRequest(
            Method.POST,
            ApiConfig.TOGGLE_FAVORITE,
            Response.Listener { response ->
                // Jika status dihapus dari favorit (0), reload list
                if (isFavorite == 0) {
                    loadFavoriteSpots()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(requireContext(), "Gagal mengubah status favorit: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spotId.toString()
                params["is_favorite"] = isFavorite.toString()
                return params
            }
        }

        Volley.newRequestQueue(requireContext()).add(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}