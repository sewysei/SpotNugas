package com.mpruy.spotnugas

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentExploreBinding

class ExploreFragment : Fragment() {

    private lateinit var binding: FragmentExploreBinding
    private lateinit var spotAdapter: SpotAdapter
    private lateinit var requestQueue: RequestQueue
    private val spotList = mutableListOf<Spot>()
    private val gson = Gson()
    private val spotRequestTag = "explore_spots"
    private val favoriteRequestTag = "explore_favorite"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requestQueue = Volley.newRequestQueue(requireContext())
        setupRecyclerView()
        setupAreaSpinner()
        setupFilterListeners()
    }

    override fun onResume() {
        super.onResume()
        spotAdapter.notifyDataSetChanged()
        loadSpotsFromApi()
    }

    private fun setupRecyclerView() {
        spotAdapter = SpotAdapter(
            spotList,
            onItemClick = { selectedSpot ->
                val intent = Intent(requireContext(), DetailSpotActivity::class.java)
                intent.putExtra(DetailSpotActivity.EXTRA_SPOT, selectedSpot)
                startActivity(intent)
            },
            onFavoriteToggle = { spot, newStatus ->
                toggleFavoriteApi(spot, newStatus)
            }
        )

        binding.rvSpots.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSpots.adapter = spotAdapter
    }

    private fun setupAreaSpinner() {
        val areas = arrayOf("Semua Area", "Sukolilo", "Tegalsari", "Sukomanunggal", "Genteng", "Tenggilis Mejoyo", "Gubeng")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, areas)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spArea.adapter = spinnerAdapter
    }

    private fun setupFilterListeners() {
        binding.btnToggleFilter.setOnClickListener {
            val isVisible = binding.cardFilterOptions.visibility == View.VISIBLE
            binding.cardFilterOptions.visibility = if (isVisible) View.GONE else View.VISIBLE
        }

        binding.btnSearch.setOnClickListener {
            loadSpotsFromApi()
        }

        binding.btnApplyFilter.setOnClickListener {
            binding.cardFilterOptions.visibility = View.GONE
            loadSpotsFromApi()
        }

        binding.btnResetFilter.setOnClickListener {
            binding.edtSearch.text?.clear()
            binding.spArea.setSelection(0)
            binding.rgSuasana.check(R.id.rbSuasanaSemua)
            binding.cbColokan.isChecked = false
            binding.cbFastWifi.isChecked = false
            binding.cbMushola.isChecked = false
            binding.cb24Jam.isChecked = false
            binding.cbParkirGratis.isChecked = false

            binding.cardFilterOptions.visibility = View.GONE
            loadSpotsFromApi()
        }
    }

    private fun loadSpotsFromApi() {
        requestQueue.cancelAll(spotRequestTag)
        binding.tvLoadingStatus.visibility = View.VISIBLE
        binding.tvEmptyState.visibility = View.GONE

        val searchQuery = binding.edtSearch.text.toString().trim()
        val selectedArea = binding.spArea.selectedItem.toString()

        val selectedSuasana = when (binding.rgSuasana.checkedRadioButtonId) {
            R.id.rbSuasanaHening -> "Hening/Fokus"
            R.id.rbSuasanaSantai -> "Santai"
            R.id.rbSuasanaRamai -> "Ramai"
            else -> "Semua"
        }
        val colokan = binding.cbColokan.isChecked
        val fastWifi = binding.cbFastWifi.isChecked
        val mushola = binding.cbMushola.isChecked
        val buka24Jam = binding.cb24Jam.isChecked
        val parkirGratis = binding.cbParkirGratis.isChecked

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.GET_SPOTS,
            Response.Listener { response ->
                binding.tvLoadingStatus.visibility = View.GONE
                if (response.isEmpty()) {
                    showLoadError("Respons server kosong")
                } else {
                    try {
                        val spotResponse = gson.fromJson(response, SpotListResponse::class.java)
                        if (spotResponse != null && spotResponse.status == "success") {
                            spotList.clear()
                            spotList.addAll(spotResponse.data)
                            spotAdapter.updateData(spotList)

                            binding.tvEmptyState.text = "Tidak ada spot yang cocok dengan filter kamu."
                            if (spotList.isEmpty()) {
                                binding.tvEmptyState.visibility = View.VISIBLE
                            } else {
                                binding.tvEmptyState.visibility = View.GONE
                            }
                        } else if (spotResponse != null) {
                            showLoadError(spotResponse.message)
                        } else {
                            showLoadError("Respons server kosong")
                        }
                    } catch (e: Exception) {
                        Log.e("ExploreFragment", "Gagal membaca respons get_spots.php", e)
                        showLoadError("Gagal membaca data dari server")
                    }
                }
            },
            Response.ErrorListener { error ->
                binding.tvLoadingStatus.visibility = View.GONE
                Log.e("ExploreFragment", "Gagal mengambil daftar spot", error)
                showLoadError("Koneksi ke server gagal")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                if (searchQuery.isNotEmpty()) params["search"] = searchQuery
                if (selectedArea != "Semua Area") params["area"] = selectedArea
                if (selectedSuasana != "Semua") params["suasana"] = selectedSuasana
                if (colokan) params["colokan"] = "1"
                if (fastWifi) params["fast_wifi"] = "1"
                if (mushola) params["mushola"] = "1"
                if (buka24Jam) params["buka_24jam"] = "1"
                if (parkirGratis) params["parkir_gratis"] = "1"
                return params
            }
        }

        request.tag = spotRequestTag
        requestQueue.add(request)
    }

    private fun showLoadError(message: String) {
        spotList.clear()
        spotAdapter.updateData(spotList)
        binding.tvEmptyState.text = message
        binding.tvEmptyState.visibility = View.VISIBLE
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
                        spotAdapter.updateFavoriteStatus(spot, isFavorite)
                        Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                    } else if (apiResponse != null) {
                        spotAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                        Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                    } else {
                        spotAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                        Toast.makeText(requireContext(), "Respons server kosong", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("ExploreFragment", "Gagal membaca respons favorit", e)
                    spotAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                    Toast.makeText(requireContext(), "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                spotAdapter.updateFavoriteStatus(spot, spot.isFavorite)
                Toast.makeText(requireContext(), "Gagal update favorit: ${error.message}", Toast.LENGTH_SHORT).show()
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
        binding.rvSpots.adapter = null
        super.onDestroyView()
    }
}
