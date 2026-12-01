package com.mpruy.spotnugas

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mpruy.spotnugas.databinding.ItemSpotCardBinding
import com.squareup.picasso.Picasso
import java.text.NumberFormat
import java.util.Locale

class SpotAdapter(
    private var spotList: List<Spot>,
    private val onItemClick: (Spot) -> Unit,
    private val onFavoriteToggle: (Spot, Int) -> Unit
) : RecyclerView.Adapter<SpotAdapter.SpotViewHolder>() {

    fun updateData(newList: List<Spot>) {
        this.spotList = newList
        notifyDataSetChanged()
    }

    inner class SpotViewHolder(val binding: ItemSpotCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpotViewHolder {
        val binding = ItemSpotCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SpotViewHolder(binding)
    }

    override fun getItemCount(): Int = spotList.size

    override fun onBindViewHolder(holder: SpotViewHolder, position: Int) {
        val spot = spotList[position]
        val binding = holder.binding
        val context = holder.itemView.context

        // 1. Tampilkan Nama, Area, Alamat
        binding.tvSpotName.text = spot.name
        binding.tvSpotArea.text = spot.area
        binding.tvSpotAddress.text = spot.address

        // 2. Load Foto dengan Picasso (Wajib Picasso)
        if (spot.imageUrl.isNotEmpty()) {
            Picasso.get()
                .load(spot.imageUrl)
                .placeholder(R.drawable.ic_coffee)
                .error(R.drawable.ic_coffee)
                .into(binding.imgSpotPhoto)
        } else {
            binding.imgSpotPhoto.setImageResource(R.drawable.ic_coffee)
        }

        // 3. Status Keramaian (Sepi / Sedang / Ramai)
        binding.tvBadgeCrowd.text = spot.crowdStatus
        when (spot.crowdStatus) {
            "Sepi" -> {
                binding.tvBadgeCrowd.setTextColor(ContextCompat.getColor(context, R.color.badge_sepi_text))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#D1FAE5"))
            }
            "Sedang" -> {
                binding.tvBadgeCrowd.setTextColor(ContextCompat.getColor(context, R.color.badge_sedang_text))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#FEF3C7"))
            }
            "Ramai" -> {
                binding.tvBadgeCrowd.setTextColor(ContextCompat.getColor(context, R.color.badge_ramai_text))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#FEE2E2"))
            }
            else -> {
                binding.tvBadgeCrowd.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#F1F5F9"))
            }
        }

        // 4. Status Favorit
        val isFav = spot.isFavorite == 1
        if (isFav) {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorite)
            binding.btnFavorite.setColorFilter(ContextCompat.getColor(context, R.color.badge_ramai_text))
        } else {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
            binding.btnFavorite.setColorFilter(Color.WHITE)
        }

        binding.btnFavorite.setOnClickListener {
            val newStatus = if (spot.isFavorite == 1) 0 else 1
            spot.isFavorite = newStatus
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(currentPosition)
            }
            onFavoriteToggle(spot, newStatus)
        }

        // 5. Featured / Voucher Diskon
        if (spot.isFeatured == 1 && !spot.discountVoucher.isNullOrEmpty()) {
            binding.layoutVoucher.visibility = View.VISIBLE
            binding.tvDiscountVoucher.text = "★ " + spot.discountVoucher
        } else {
            binding.layoutVoucher.visibility = View.GONE
        }

        // 6. Badges Fasilitas (Wi-Fi, Colokan, Suasana)
        binding.tvBadgeWifi.text = spot.wifiSpeed
        binding.tvBadgeSuasana.text = spot.suasana
        binding.layoutColokanBadge.visibility = if (spot.hasPowerOutlets == 1) View.VISIBLE else View.GONE

        // 7. Format Harga Minimal Order (Rupiah)
        val localeId = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeId).apply {
            maximumFractionDigits = 0
        }
        val formattedPrice = formatter.format(spot.minOrderPrice.toLong())
        binding.tvMinOrderPrice.text = "Min. Order: $formattedPrice"

        // 8. Rating & Jumlah Review
        if (spot.reviews.isNotEmpty()) {
            val avgRating = spot.reviews.map { it.rating }.average()
            val formattedRating = String.format(Locale.US, "%.1f", avgRating)
            binding.tvRatingReviews.text = "$formattedRating (${spot.reviews.size} ulasan)"
        } else {
            binding.tvRatingReviews.text = "Belum ada ulasan"
        }

        // 9. Klik Card -> Buka Detail
        holder.itemView.setOnClickListener {
            onItemClick(spot)
        }
    }
}