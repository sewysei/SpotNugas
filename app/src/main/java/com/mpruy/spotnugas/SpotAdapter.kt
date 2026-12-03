package com.mpruy.spotnugas

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mpruy.spotnugas.databinding.ItemSpotCardBinding
import com.squareup.picasso.Picasso

class SpotAdapter(
    private var spotList: List<Spot>,
    private val onItemClick: (Spot) -> Unit,
    private val onFavoriteToggle: (Spot, Int) -> Unit
) : RecyclerView.Adapter<SpotAdapter.SpotViewHolder>() {

    fun updateData(newList: List<Spot>) {
        this.spotList = newList
        notifyDataSetChanged()
    }

    fun updateFavoriteStatus(spot: Spot, newStatus: Int) {
        spot.isFavorite = newStatus
        notifyDataSetChanged()
    }

    class SpotViewHolder(val binding: ItemSpotCardBinding) : RecyclerView.ViewHolder(binding.root) {
        lateinit var picasso: Picasso
        var imageUrl: String? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpotViewHolder {
        val binding = ItemSpotCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = SpotViewHolder(binding)
        val builder = Picasso.Builder(parent.context)
        builder.listener { _, uri, exception ->
            exception.printStackTrace()
            if (holder.imageUrl == uri.toString()) {
                holder.binding.imgSpotPhoto.setImageResource(R.drawable.ic_coffee)
            }
        }
        holder.picasso = builder.build()
        return holder
    }

    override fun getItemCount(): Int = spotList.size

    override fun onBindViewHolder(holder: SpotViewHolder, position: Int) {
        val spot = spotList[position]
        val binding = holder.binding
        val context = holder.itemView.context

        binding.tvSpotName.text = spot.name
        binding.tvSpotArea.text = spot.area
        binding.tvSpotAddress.text = spot.address

        holder.imageUrl = spot.imageUrl
        if (spot.imageUrl != null && spot.imageUrl != "") {
            binding.imgSpotPhoto.setImageResource(R.drawable.ic_coffee)
            holder.picasso.load(spot.imageUrl).into(binding.imgSpotPhoto)
        } else {
            holder.picasso.load(spot.imageUrl).into(binding.imgSpotPhoto)
            binding.imgSpotPhoto.setImageResource(R.drawable.ic_coffee)
        }

        binding.tvBadgeCrowd.text = spot.crowdStatus
        when (spot.crowdStatus) {
            "Sepi" -> {
                binding.tvBadgeCrowd.setTextColor(Color.parseColor("#059669"))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#D1FAE5"))
            }
            "Sedang" -> {
                binding.tvBadgeCrowd.setTextColor(Color.parseColor("#D97706"))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#FEF3C7"))
            }
            "Ramai" -> {
                binding.tvBadgeCrowd.setTextColor(Color.parseColor("#DC2626"))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#FEE2E2"))
            }
            else -> {
                binding.tvBadgeCrowd.setTextColor(Color.parseColor("#475569"))
                binding.tvBadgeCrowd.setBackgroundColor(Color.parseColor("#F1F5F9"))
            }
        }

        binding.btnFavorite.isEnabled = true
        val isFav = spot.isFavorite == 1
        if (isFav) {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorite_card_active)
        } else {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorite_card_border)
        }

        binding.btnFavorite.setOnClickListener {
            val newStatus = if (spot.isFavorite == 1) 0 else 1
            binding.btnFavorite.isEnabled = false
            onFavoriteToggle(spot, newStatus)
        }

        if (spot.isFeatured == 1 && spot.discountVoucher != null && spot.discountVoucher != "") {
            binding.layoutVoucher.visibility = View.VISIBLE
            binding.tvDiscountVoucher.text = spot.discountVoucher
        } else {
            binding.layoutVoucher.visibility = View.GONE
        }

        binding.tvBadgeWifi.text = spot.wifiSpeed
        binding.tvBadgeSuasana.text = spot.suasana
        binding.layoutColokanBadge.visibility = if (spot.hasPowerOutlets == 1) View.VISIBLE else View.GONE

        binding.tvMinOrderPrice.text = "Min. Order: Rp ${spot.minOrderPrice}"

        if (spot.reviews.isNotEmpty()) {
            var totalRating = 0
            for (review in spot.reviews) {
                totalRating += review.rating
            }
            val avgRating = totalRating.toDouble() / spot.reviews.size
            val formattedRating = String.format("%.1f", avgRating)
            binding.tvRatingReviews.text = "$formattedRating (${spot.reviews.size} ulasan)"
        } else {
            binding.tvRatingReviews.text = "Belum ada ulasan"
        }

        holder.itemView.setOnClickListener {
            onItemClick(spot)
        }
    }
}
