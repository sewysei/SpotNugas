package com.mpruy.spotnugas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentFavoriteBinding

class FavoriteFragment : Fragment() {

    private lateinit var binding: FragmentFavoriteBinding
    private lateinit var favoriteAdapter: SpotAdapter
    private lateinit var requestQueue: RequestQueue
    private val favoriteSpots = mutableListOf<Spot>()
    private val gson = Gson()
    private val spotRequestTag = "favorite_spots"
    private val favoriteRequestTag = "favorite_toggle"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requestQueue = Volley.newRequestQueue(requireContext())
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        favoriteAdapter.notifyDataSetChanged()
        loadFavoriteSpots()
    }

    private fun setupRecyclerView() {
        favoriteAdapter = SpotAdapter(
            favoriteSpots,
            onItemClick = { selectedSpot ->
                val intent = Intent(requireContext(), DetailSpotActivity::class.java)
                intent.putExtra(DetailSpotActivity.EXTRA_SPOT, selectedSpot)
                startActivity(intent)
            },
            onFavoriteToggle = { spot, newStatus ->
                toggleFavoriteApi(spot, newStatus)
            }
        )

        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.adapter = favoriteAdapter
    }
    private fun loadFavoriteSpots() {
        requestQueue.cancelAll(spotRequestTag)
        binding.tvLoadingStatusFav.visibility = View.VISIBLE
        binding.layoutEmptyState.visibility = View.GONE

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.GET_SPOTS,
            Response.Listener { response ->
                binding.tvLoadingStatusFav.visibility = View.GONE
                if (response.isEmpty()) {
                    showLoadError("Respons server kosong")
                } else {
                    try {
                        val spotResponse = gson.fromJson(response, SpotListResponse::class.java)
                        if (spotResponse != null && spotResponse.status == "success") {
                            favoriteSpots.clear()
                            favoriteSpots.addAll(spotResponse.data)
                            favoriteAdapter.updateData(favoriteSpots)

                            binding.tvFavoriteStateTitle.text = "Belum Ada Kafe Favorit"
                            binding.tvFavoriteStateDescription.text = "Klik ikon hati pada kartu kafe di halaman Jelajah untuk menyimpannya di sini."
                            if (favoriteSpots.isEmpty()) {
                                binding.layoutEmptyState.visibility = View.VISIBLE
                            } else {
                                binding.layoutEmptyState.visibility = View.GONE
                            }
                        } else if (spotResponse != null) {
                            showLoadError(spotResponse.message)
                        } else {
                            showLoadError("Respons server kosong")
                        }
                    } catch (e: Exception) {
                        Log.e("FavoriteFragment", "Gagal membaca daftar favorit", e)
                        showLoadError("Gagal membaca data dari server")
                    }
                }
            },
            Response.ErrorListener { error ->
                binding.tvLoadingStatusFav.visibility = View.GONE
                Log.e("FavoriteFragment", "Gagal mengambil daftar favorit", error)
                showLoadError("Koneksi ke server gagal")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["is_favorite"] = "1"
                return params
            }
        }

        request.tag = spotRequestTag
        requestQueue.add(request)
    }

    private fun showLoadError(message: String) {
        favoriteSpots.clear()
        favoriteAdapter.updateData(favoriteSpots)
        binding.tvFavoriteStateTitle.text = "Gagal Memuat Favorit"
        binding.tvFavoriteStateDescription.text = message
        binding.layoutEmptyState.visibility = View.VISIBLE
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
    private fun toggleFavoriteApi(spot: Spot, isFavorite: Int) {
        val request = object : StringRequest(
            Method.POST,
            ApiConfig.TOGGLE_FAVORITE,
            Response.Listener { response ->
                try {
                    val apiResponse = gson.fromJson(response, BaseApiResponse::class.java)
                    if (apiResponse != null && apiResponse.status == "success") {
                        favoriteAdapter.updateFavoriteStatus(spot, isFavorite)
                        Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                        if (isFavorite == 0) {
                            loadFavoriteSpots()
                        }
                    } else if (apiResponse != null) {
                        favoriteAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                        Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                    } else {
                        favoriteAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                        Toast.makeText(requireContext(), "Respons server kosong", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("FavoriteFragment", "Gagal membaca respons favorit", e)
                    favoriteAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                    Toast.makeText(requireContext(), "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                favoriteAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                Toast.makeText(requireContext(), "Gagal mengubah status favorit: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spot.id.toString()
                params["is_favorite"] = isFavorite.toString()
                return params
            }
        }

        request.tag = favoriteRequestTag
        requestQueue.add(request)
    }

    override fun onStop() {
        requestQueue.cancelAll(spotRequestTag)
        requestQueue.cancelAll(favoriteRequestTag)
        super.onStop()
    }

    override fun onDestroyView() {
        binding.rvFavorites.adapter = null
        super.onDestroyView()
    }
}
