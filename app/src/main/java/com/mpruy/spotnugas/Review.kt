package com.mpruy.spotnugas

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Review(
    @SerializedName("id")
    val id: Int,

    @SerializedName("spot_id")
    val spotId: Int,

    @SerializedName("user_name")
    val userName: String,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("comment")
    val comment: String,

    @SerializedName("created_at")
    val createdAt: String
) : Serializable
