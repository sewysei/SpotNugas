package com.mpruy.spotnugas

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentExploreBinding

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private lateinit var spotAdapter: SpotAdapter
    private val spotList = mutableListOf<Spot>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupAreaSpinner()
        setupFilterListeners()
    }

    override fun onResume() {
        super.onResume()
        loadSpotsFromApi()
    }

    private fun setupRecyclerView() {
        spotAdapter = SpotAdapter(
            spotList,
            onItemClick = { selectedSpot ->
                // Explicit Intent ke DetailSpotActivity
                val intent = Intent(requireContext(), DetailSpotActivity::class.java).apply {
                    putExtra(DetailSpotActivity.EXTRA_SPOT, selectedSpot)
                }
                startActivity(intent)
            },
            onFavoriteToggle = { spot, newStatus ->
                toggleFavoriteApi(spot.id, newStatus)
            }
        )

        binding.rvSpots.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = spotAdapter
        }
    }

    private fun setupAreaSpinner() {
        val areas = arrayOf("Semua Area", "Lowokwaru", "Klojen", "Sukun", "Blimbing", "Kedungkandang")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, areas)
        binding.spArea.adapter = spinnerAdapter
    }

    private fun setupFilterListeners() {
        // Toggle panel filter ekstra
        binding.btnToggleFilter.setOnClickListener {
            val isVisible = binding.cardFilterOptions.visibility == View.VISIBLE
            binding.cardFilterOptions.visibility = if (isVisible) View.GONE else View.VISIBLE
        }

        // Search via keyboard IME Action
        binding.edtSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                loadSpotsFromApi()
                true
            } else false
        }

        // Tombol Terapkan Filter
        binding.btnApplyFilter.setOnClickListener {
            binding.cardFilterOptions.visibility = View.GONE
            loadSpotsFromApi()
        }

        // Tombol Reset Filter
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

    /**
     * Memanggil API get_spots.php menggunakan Volley StringRequest (POST)
     * Parameter dikirim via override getParams()
     */
    private fun loadSpotsFromApi() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmptyState.visibility = View.GONE

        val searchQuery = binding.edtSearch.text.toString().trim()
        val selectedArea = binding.spArea.selectedItem.toString()

        val selectedSuasana = when (binding.rgSuasana.checkedRadioButtonId) {
            R.id.rbSuasanaHening -> "Hening/Fokus"
            R.id.rbSuasanaSantai -> "Santai"
            R.id.rbSuasanaRamai -> "Ramai"
            else -> "Semua"
        }

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.GET_SPOTS,
            Response.Listener { response ->
                binding.progressBar.visibility = View.GONE
                Log.d("API_RESPONSE", "Response get_spots: $response")
                try {
                    if (response.isBlank()) {
                        throw IllegalStateException("Respons get_spots.php kosong")
                    }
                    // Parsing JSON menggunakan Gson
                    val spotResponse = Gson().fromJson(response, SpotListResponse::class.java)
                        ?: throw IllegalStateException("Respons JSON get_spots.php kosong")
                    if (spotResponse.status == "success") {
                        spotList.clear()
                        spotList.addAll(spotResponse.data)
                        spotAdapter.updateData(spotList)

                        if (spotList.isEmpty()) {
                            binding.tvEmptyState.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyState.visibility = View.GONE
                        }
                    } else {
                        Toast.makeText(requireContext(), spotResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("API_RESPONSE", "Gagal membaca respons get_spots.php", e)
                    Toast.makeText(requireContext(), "Gagal membaca data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.progressBar.visibility = View.GONE
                Toast.makeText(requireContext(), "Koneksi ke server gagal: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                if (searchQuery.isNotEmpty()) params["search"] = searchQuery
                if (selectedArea != "Semua Area") params["area"] = selectedArea
                if (selectedSuasana != "Semua") params["suasana"] = selectedSuasana
                if (binding.cbColokan.isChecked) params["colokan"] = "1"
                if (binding.cbFastWifi.isChecked) params["fast_wifi"] = "1"
                if (binding.cbMushola.isChecked) params["mushola"] = "1"
                if (binding.cb24Jam.isChecked) params["buka_24jam"] = "1"
                if (binding.cbParkirGratis.isChecked) params["parkir_gratis"] = "1"
                return params
            }
        }

        Volley.newRequestQueue(requireContext()).add(request)
    }

    /**
     * Memanggil API toggle_favorite.php via Volley POST
     */
    private fun toggleFavoriteApi(spotId: Int, isFavorite: Int) {
        val request = object : StringRequest(
            Method.POST,
            ApiConfig.TOGGLE_FAVORITE,
            Response.Listener { response ->
                // Status berhasil diperbarui
            },
            Response.ErrorListener { error ->
                Toast.makeText(requireContext(), "Gagal update favorit: ${error.message}", Toast.LENGTH_SHORT).show()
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
