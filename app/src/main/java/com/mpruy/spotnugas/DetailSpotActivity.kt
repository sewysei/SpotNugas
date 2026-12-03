package com.mpruy.spotnugas

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.mpruy.spotnugas.databinding.ActivityDetailSpotBinding
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailSpotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailSpotBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var requestQueue: RequestQueue
    private val gson = Gson()
    private val requestTag = "detail_spot"

    private var currentSpot: Spot? = null
    private val reviewList = mutableListOf<Review>()

    companion object {
        const val EXTRA_SPOT = "extra_spot"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailSpotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        requestQueue = Volley.newRequestQueue(this)

        sharedPreferences = getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE)

        // Ambil objek Spot yang dikirim via Explicit Intent
        currentSpot = intent.getSerializableExtra(EXTRA_SPOT) as? Spot

        if (currentSpot == null) {
            Toast.makeText(this, "Data spot tidak ditemukan!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViewData()
        setupReviewsRecyclerView()
        setupRatingSpinner()
        setupImplicitIntents()
        setupCrowdStatusButtons()
        setupAddReviewAction()
        setupFavoriteAction()

        binding.btnBack.setOnClickListener {
            finish()
        }

        // Muat data ulasan terbaru dari backend
        fetchLatestSpotDetails()
    }

    private fun setupViewData() {
        val spot = currentSpot ?: return

        // 1. Load Foto dengan Picasso
        if (spot.imageUrl != null && spot.imageUrl != "") {
            binding.imgDetailPhoto.setImageResource(R.drawable.ic_coffee)
            val picasso = Picasso.Builder(this)
            picasso.listener { _, _, exception -> exception.printStackTrace() }
            picasso.build().load(spot.imageUrl).into(binding.imgDetailPhoto)
        } else {
            binding.imgDetailPhoto.setImageResource(R.drawable.ic_coffee)
        }

        // 2. Info Teks Dasar
        binding.tvDetailName.text = spot.name
        binding.tvDetailArea.text = "Kecamatan " + spot.area
        binding.tvDetailAddress.text = "📍 " + spot.address
        if (spot.description.isEmpty()) {
            binding.tvDetailDescription.text = "Belum ada deskripsi mendalam untuk spot ini."
        } else {
            binding.tvDetailDescription.text = spot.description
        }

        // 3. Format Harga Rupiah
        binding.tvDetailMinOrder.text = "Min. Order: Rp ${spot.minOrderPrice}"

        // 4. Spesifikasi & Fasilitas
        binding.tvDetailWifi.text = "Kecepatan Wi-Fi: " + spot.wifiSpeed
        binding.tvDetailColokan.text = "Colokan Tiap Meja: " + if (spot.hasPowerOutlets == 1) "Tersedia" else "Terbatas/Tidak Ada"
        binding.tvDetailSuasana.text = "Suasana Tempat: " + spot.suasana
        binding.tvDetailMushola.text = "Mushola: " + if (spot.hasMushola == 1) "Tersedia & Bersih" else "Tidak Tersedia"
        binding.tvDetail24Jam.text = "Jam Operasional: " + if (spot.is24Hours == 1) "Buka 24 Jam Nonstop" else "Jam Operasional Reguler"
        binding.tvDetailParkir.text = "Parkir: " + if (spot.hasFreeParking == 1) "Gratis & Luas" else "Berbayar / Terbatas"

        // 5. Featured / Voucher Banner
        if (spot.isFeatured == 1 && spot.discountVoucher != null && spot.discountVoucher != "") {
            binding.cardDetailVoucher.visibility = View.VISIBLE
            binding.tvDetailVoucherText.text = "VOUCHER SPOTNUGAS: " + spot.discountVoucher
        } else {
            binding.cardDetailVoucher.visibility = View.GONE
        }

        updateCrowdBadgeUI(spot.crowdStatus)
        updateFavoriteIconUI(spot.isFavorite == 1)
    }

    private fun updateCrowdBadgeUI(status: String) {
        binding.tvDetailCrowdBadge.text = "Kondisi: $status"
        when (status) {
            "Sepi" -> {
                binding.tvDetailCrowdBadge.setTextColor(Color.parseColor("#059669"))
                binding.tvDetailCrowdBadge.setBackgroundColor(Color.parseColor("#D1FAE5"))
            }
            "Sedang" -> {
                binding.tvDetailCrowdBadge.setTextColor(Color.parseColor("#D97706"))
                binding.tvDetailCrowdBadge.setBackgroundColor(Color.parseColor("#FEF3C7"))
            }
            "Ramai" -> {
                binding.tvDetailCrowdBadge.setTextColor(Color.parseColor("#DC2626"))
                binding.tvDetailCrowdBadge.setBackgroundColor(Color.parseColor("#FEE2E2"))
            }
        }
    }

    private fun updateFavoriteIconUI(isFav: Boolean) {
        if (isFav) {
            binding.btnDetailFavorite.setImageResource(R.drawable.ic_favorite)
        } else {
            binding.btnDetailFavorite.setImageResource(R.drawable.ic_favorite_border)
        }
    }

    private fun setupReviewsRecyclerView() {
        val spot = currentSpot ?: return
        reviewList.clear()
        reviewList.addAll(spot.reviews)

        reviewAdapter = ReviewAdapter(reviewList)
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(this@DetailSpotActivity)
            adapter = reviewAdapter
        }

        checkEmptyReviewsState()
    }

    private fun checkEmptyReviewsState() {
        if (reviewList.isEmpty()) {
            binding.tvEmptyReviews.visibility = View.VISIBLE
            binding.rvReviews.visibility = View.GONE
        } else {
            binding.tvEmptyReviews.visibility = View.GONE
            binding.rvReviews.visibility = View.VISIBLE
        }
    }

    private fun setupRatingSpinner() {
        val ratingOptions = arrayOf("5 Bintang", "4 Bintang", "3 Bintang", "2 Bintang", "1 Bintang")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ratingOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spReviewRating.adapter = spinnerAdapter
    }

    /**
     * IMPLICIT INTENT 1: Navigasi Google Maps
     * IMPLICIT INTENT 2: Share WhatsApp / Sosmed
     */
    private fun setupImplicitIntents() {
        val spot = currentSpot ?: return

        // 1. Implicit Intent Google Maps
        binding.btnOpenMaps.setOnClickListener {
            val mapsUrl = "https://www.google.com/maps/search/?api=1&query=${spot.name},${spot.address}"
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl))
            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                Log.e("DetailSpot", "Gagal membuka peta", e)
                Toast.makeText(this, "Peta tidak dapat dibuka. Periksa aplikasi peta atau browser", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Implicit Intent Share (ACTION_SEND)
        binding.btnShare.setOnClickListener {
            val shareText = "Yuk nugas bareng di ${spot.name}!\n\n" +
                    "📍 Alamat: ${spot.address} (${spot.area})\n" +
                    "Wi-Fi: ${spot.wifiSpeed}\n" +
                    "Colokan: ${if (spot.hasPowerOutlets == 1) "Ada di tiap meja" else "Terbatas"}\n" +
                    "Min. Order: Rp ${spot.minOrderPrice} | Suasana: ${spot.suasana}\n" +
                    "Kondisi saat ini: ${spot.crowdStatus}\n\n" +
                    "Ditemukan via aplikasi SpotNugas"

            val sendIntent = Intent()
            sendIntent.action = Intent.ACTION_SEND
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText)
            sendIntent.type = "text/plain"
            val shareIntent = Intent.createChooser(sendIntent, "Bagikan spot nugas lewat...")
            startActivity(shareIntent)
        }
    }

    /**
     * Update Status Keramaian via Volley POST ke update_crowd.php
     */
    private fun setupCrowdStatusButtons() {
        binding.btnSetSepi.setOnClickListener { updateCrowdApi("Sepi") }
        binding.btnSetSedang.setOnClickListener { updateCrowdApi("Sedang") }
        binding.btnSetRamai.setOnClickListener { updateCrowdApi("Ramai") }
    }

    private fun updateCrowdApi(newStatus: String) {
        val spot = currentSpot ?: return

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.UPDATE_CROWD,
            Response.Listener { response ->
                try {
                    val apiResponse = gson.fromJson(response, BaseApiResponse::class.java)
                    if (apiResponse.status == "success") {
                        spot.crowdStatus = newStatus
                        updateCrowdBadgeUI(newStatus)
                        Toast.makeText(this, "Terima kasih! Keramaian diperbarui menjadi $newStatus", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, apiResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("DetailSpot", "Gagal membaca respons keramaian", e)
                    Toast.makeText(this, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Gagal update keramaian: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spot.id.toString()
                params["crowd_status"] = newStatus
                return params
            }
        }

        request.tag = requestTag
        requestQueue.add(request)
    }

    /**
     * Tambah Ulasan via Volley POST ke add_review.php
     */
    private fun setupAddReviewAction() {
        binding.btnSubmitReview.setOnClickListener {
            addReview()
        }
    }

    private fun addReview() {
        val spot = currentSpot ?: return
        val comment = binding.edtReviewComment.text.toString().trim()
        val userName = sharedPreferences.getString(LoginActivity.KEY_USERNAME, "Pengunjung") ?: "Pengunjung"

        // Hitung nilai rating dari pilihan spinner (5 Bintang = 5, dst)
        val selectedPosition = binding.spReviewRating.selectedItemPosition
        val rating = 5 - selectedPosition

        if (comment.isEmpty()) {
            binding.tilReviewComment.error = "Tulis sedikit ulasan mengenai tempat ini!"
            return
        } else {
            binding.tilReviewComment.error = null
        }

        binding.btnSubmitReview.isEnabled = false

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.ADD_REVIEW,
            Response.Listener { response ->
                binding.btnSubmitReview.isEnabled = true
                try {
                    val apiResponse = gson.fromJson(response, BaseApiResponse::class.java)
                    if (apiResponse.status == "success") {
                        Toast.makeText(this, "Ulasan berhasil dikirim!", Toast.LENGTH_SHORT).show()
                        binding.edtReviewComment.text?.clear()

                        // Tambahkan ulasan baru langsung ke list RecyclerView secara responsif
                        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        val newReview = Review(
                            id = 0,
                            spotId = spot.id,
                            userName = userName,
                            rating = rating,
                            comment = comment,
                            createdAt = sdf.format(Date())
                        )
                        reviewList.add(0, newReview)
                        reviewAdapter.updateReviews(reviewList)
                        checkEmptyReviewsState()
                    } else {
                        Toast.makeText(this, apiResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Respon: $response", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                binding.btnSubmitReview.isEnabled = true
                Toast.makeText(this, "Gagal mengirim ulasan: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spot.id.toString()
                params["user_name"] = userName
                params["rating"] = rating.toString()
                params["comment"] = comment
                return params
            }
        }

        request.tag = requestTag
        requestQueue.add(request)
    }

    /**
     * Bookmark / Favorit via Volley POST ke toggle_favorite.php
     */
    private fun setupFavoriteAction() {
        binding.btnDetailFavorite.setOnClickListener {
            toggleFavorite()
        }
    }

    private fun toggleFavorite() {
        val spot = currentSpot ?: return
        val newFavStatus = if (spot.isFavorite == 1) 0 else 1

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.TOGGLE_FAVORITE,
            Response.Listener { response ->
                try {
                    val apiResponse = gson.fromJson(response, BaseApiResponse::class.java)
                    if (apiResponse.status == "success") {
                        spot.isFavorite = newFavStatus
                        updateFavoriteIconUI(newFavStatus == 1)
                        val msg = if (newFavStatus == 1) "Spot ditambahkan ke favorit!" else "Spot dihapus dari favorit"
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, apiResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("DetailSpot", "Gagal membaca respons favorit", e)
                    Toast.makeText(this, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Gagal mengubah favorit: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spot.id.toString()
                params["is_favorite"] = newFavStatus.toString()
                return params
            }
        }

        request.tag = requestTag
        requestQueue.add(request)
    }

    /**
     * Muat ulang data terbaru (ulasan & status keramaian) dari get_spots.php
     */
    private fun fetchLatestSpotDetails() {
        val spot = currentSpot ?: return

        val request = object : StringRequest(
            Method.POST,
            ApiConfig.GET_SPOTS,
            Response.Listener { response ->
                try {
                    val spotResponse = gson.fromJson(response, SpotListResponse::class.java)
                    if (spotResponse.status == "success") {
                        if (spotResponse.data.isNotEmpty()) {
                            val updatedSpot = spotResponse.data.first()
                            currentSpot = updatedSpot

                            reviewList.clear()
                            reviewList.addAll(updatedSpot.reviews)
                            reviewAdapter.updateReviews(reviewList)
                            checkEmptyReviewsState()

                            updateCrowdBadgeUI(updatedSpot.crowdStatus)
                            updateFavoriteIconUI(updatedSpot.isFavorite == 1)
                        } else {
                            Toast.makeText(this, "Data spot tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, spotResponse.message, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("DetailSpot", "Gagal membaca detail terbaru", e)
                    Toast.makeText(this, "Gagal memuat detail terbaru", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Log.e("DetailSpot", "Gagal mengambil detail terbaru", error)
                Toast.makeText(this, "Gagal mengambil detail terbaru", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["spot_id"] = spot.id.toString()
                return params
            }
        }

        request.tag = requestTag
        requestQueue.add(request)
    }

    override fun onStart() {
        super.onStart()
        binding.btnSubmitReview.isEnabled = true
    }

    override fun onStop() {
        requestQueue.cancelAll(requestTag)
        super.onStop()
    }
}
