package com.mpruy.spotnugas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mpruy.spotnugas.databinding.ItemReviewCardBinding

class ReviewAdapter(
    private var reviewList: List<Review>
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    fun updateReviews(newList: List<Review>) {
        this.reviewList = newList
        notifyDataSetChanged()
    }

    class ReviewViewHolder(val binding: ItemReviewCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReviewViewHolder(binding)
    }

    override fun getItemCount(): Int = reviewList.size

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = reviewList[position]
        val binding = holder.binding

        binding.tvReviewerName.text = review.userName
        if (review.createdAt.isEmpty()) {
            binding.tvReviewDate.text = "Baru saja"
        } else {
            binding.tvReviewDate.text = review.createdAt
        }
        binding.tvReviewRating.text = review.rating.toString()
        binding.tvReviewComment.text = review.comment

        val initial = if (review.userName.isNotEmpty()) {
            review.userName.first().uppercase()
        } else {
            "U"
        }
        binding.tvAvatarInitial.text = initial
    }
}
