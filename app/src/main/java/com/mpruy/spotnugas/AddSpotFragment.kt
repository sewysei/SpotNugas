package com.mpruy.spotnugas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.FragmentAddSpotBinding

class AddSpotFragment : Fragment() {

    private lateinit var binding: FragmentAddSpotBinding
    private val gson = Gson()
    private lateinit var requestQueue: RequestQueue
    private val requestTag = "tambah_spot"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddSpotBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requestQueue = Volley.newRequestQueue(requireContext())
        setupAreaSpinner()
        setupSubmitButton()
    }

    private fun setupAreaSpinner() {
        val areas = arrayOf("Lowokwaru", "Klojen", "Sukun", "Blimbing", "Kedungkandang")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, areas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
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

            if (name.isEmpty()) {
                binding.tilSpotName.error = "Nama spot wajib diisi!"
            } else {
                binding.tilSpotName.error = null
            }

            if (address.isEmpty()) {
                binding.tilAddress.error = "Alamat spot wajib diisi!"
            } else {
                binding.tilAddress.error = null
            }

            if (!name.isEmpty() && !address.isEmpty()) {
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
                val minPrice = if (minPriceStr.isEmpty()) "15000" else minPriceStr
                val wifiSpeedValue = if (wifiSpeed.isEmpty()) "50 Mbps" else wifiSpeed

                submitSpotToApi(
                    name = name,
                    area = area,
                    address = address,
                    description = description,
                    minPrice = minPrice,
                    suasana = suasana,
                    wifiSpeed = wifiSpeedValue,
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
    }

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
        binding.tvSubmitStatus.visibility = View.VISIBLE
        binding.btnSubmitSpot.isEnabled = false

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.ADD_SPOT,
            Response.Listener { response ->
                if (view != null) {
                    binding.tvSubmitStatus.visibility = View.GONE
                    binding.btnSubmitSpot.isEnabled = true
                    try {
                        val apiResponse = gson.fromJson(response, BaseApiResponse::class.java)
                        if (apiResponse.status == "success") {
                            Toast.makeText(requireContext(), "Spot baru berhasil ditambahkan!", Toast.LENGTH_LONG).show()
                            resetForm()

                            val viewPager = requireActivity().findViewById<ViewPager2>(R.id.viewPager)
                            viewPager.currentItem = 0
                        } else {
                            Toast.makeText(requireContext(), apiResponse.message, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Respon server: $response", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener { error ->
                if (view != null) {
                    binding.tvSubmitStatus.visibility = View.GONE
                    binding.btnSubmitSpot.isEnabled = true
                    Toast.makeText(requireContext(), "Gagal mengirim data: ${error.message}", Toast.LENGTH_SHORT).show()
                }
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

        request.tag = requestTag
        requestQueue.add(request)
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
        requestQueue.cancelAll(requestTag)
        super.onDestroyView()
    }
}
