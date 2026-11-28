package com.mpruy.spotnugas

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.viewpager2.widget.ViewPager2
import com.android.volley.Request.Method
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentAddSpotBinding

class AddSpotFragment : Fragment() {

    private var _binding:   FragmentAddSpotBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddSpotBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAreaSpinner()
        setupSubmitButton()
    }

    private fun setupAreaSpinner() {
        val areas = arrayOf("Lowokwaru", "Klojen", "Sukun", "Blimbing", "Kedungkandang")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, areas)
        binding.spAddArea.adapter = adapter
    }

    private fun setupSubmitButton() {
        binding.btnSubmitSpot.setOnClickListener {
            val name = binding.edtSpotName.text.toString().trim()
            val address = binding.edtAddress.text.toString().trim()
            val description = binding.edtDescription.text.toString().trim()
            val minPriceStr = binding.edtMinPrice.text.toString().trim()
            val wifiSpeed = binding.edtWifiSpeed.text.toString().trim()
            val imageUrl = binding.edtImageUrl.text.toString().trim()
            val voucher = binding.edtVoucher.text.toString().trim()
            val area = binding.spAddArea.selectedItem.toString()

            // Validasi Input Wajib
            if (name.isEmpty()) {
                binding.tilSpotName.error = "Nama spot wajib diisi!"
                binding.edtSpotName.requestFocus()
                return@setOnClickListener
            } else {
                binding.tilSpotName.error = null
            }

            if (address.isEmpty()) {
                binding.tilAddress.error = "Alamat spot wajib diisi!"
                binding.edtAddress.requestFocus()
                return@setOnClickListener
            } else {
                binding.tilAddress.error = null
            }

            val suasana = when (binding.rgAddSuasana.checkedRadioButtonId) {
                R.id.rbAddHening -> "Hening/Fokus"
                R.id.rbAddRamai -> "Ramai"
                else -> "Santai"
            }

            val hasPowerOutlets = if (binding.cbAddColokan.isChecked) "1" else "0"
            val hasFastWifi = if (binding.cbAddFastWifi.isChecked) "1" else "0"
            val hasMushola = if (binding.cbAddMushola.isChecked) "1" else "0"
            val is24Hours = if (binding.cbAdd24Jam.isChecked) "1" else "0"
            val hasFreeParking = if (binding.cbAddParkir.isChecked) "1" else "0"
            val isFeatured = if (binding.cbAddFeatured.isChecked) "1" else "0"

            submitSpotToApi(
                name = name,
                area = area,
                address = address,
                description = description,
                minPrice = minPriceStr.ifEmpty { "15000" },
                suasana = suasana,
                wifiSpeed = wifiSpeed.ifEmpty { "50 Mbps" },
                hasPowerOutlets = hasPowerOutlets,
                hasFastWifi = hasFastWifi,
                hasMushola = hasMushola,
                is24Hours = is24Hours,
                hasFreeParking = hasFreeParking,
                isFeatured = isFeatured,
                voucher = voucher,
                imageUrl = imageUrl
            )
        }
    }

    /**
     * Mengirim data kafe baru via Volley StringRequest (POST)
     * Mengoverride getParams() sesuai spesifikasi
     */
    private fun submitSpotToApi(
        name: String,
        area: String,
        address: String,
        description: String,
        minPrice: String,
        suasana: String,
        wifiSpeed: String,
        hasPowerOutlets: String,
        hasFastWifi: String,
        hasMushola: String,
        is24Hours: String,
        hasFreeParking: String,
        isFeatured: String,
        voucher: String,
        imageUrl: String
    ) {
        binding.progressSubmit.visibility = View.VISIBLE
        binding.btnSubmitSpot.isEnabled = false

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.ADD_SPOT,
            Response.Listener { response ->
                binding.progressSubmit.visibility = View.GONE
                binding.btnSubmitSpot.isEnabled = true
                try {
                    val apiResponse = Gson().fromJson(response, BaseApiResponse::class.java)
                    if (apiResponse.status == "success") {
                        Toast.makeText(requireContext(), "Spot baru berhasil ditambahkan!", Toast.LENGTH_LONG).show()
                        resetForm()

                        // Arahkan kembali ke tab Jelajah (Tab 0) agar user langsung melihat hasilnya
                        activity?.findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 0
                    } else {
                        Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Respon server: $response", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.progressSubmit.visibility = View.GONE
                binding.btnSubmitSpot.isEnabled = true
                Toast.makeText(requireContext(), "Gagal mengirim data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["name"] = name
                params["area"] = area
                params["address"] = address
                params["description"] = description
                params["min_order_price"] = minPrice
                params["suasana"] = suasana
                params["crowd_status"] = "Sedang" // Default status keramaian saat dibuat
                params["wifi_speed"] = wifiSpeed
                params["has_power_outlets"] = hasPowerOutlets
                params["has_fast_wifi"] = hasFastWifi
                params["has_mushola"] = hasMushola
                params["is_24_hours"] = is24Hours
                params["has_free_parking"] = hasFreeParking
                params["is_featured"] = isFeatured
                params["discount_voucher"] = voucher
                params["image_url"] = imageUrl
                return params
            }
        }

        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun resetForm() {
        binding.edtSpotName.text?.clear()
        binding.edtAddress.text?.clear()
        binding.edtDescription.text?.clear()
        binding.edtMinPrice.setText("15000")
        binding.edtWifiSpeed.setText("50 Mbps")
        binding.edtImageUrl.text?.clear()
        binding.edtVoucher.text?.clear()
        binding.rgAddSuasana.check(R.id.rbAddSantai)
        binding.cbAddColokan.isChecked = true
        binding.cbAddFastWifi.isChecked = true
        binding.cbAddMushola.isChecked = false
        binding.cbAdd24Jam.isChecked = false
        binding.cbAddParkir.isChecked = false
        binding.cbAddFeatured.isChecked = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}