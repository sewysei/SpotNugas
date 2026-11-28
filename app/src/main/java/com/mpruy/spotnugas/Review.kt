package com.mpruy.spotnugas

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Review(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("spot_id")
    val spotId: Int = 0,

    @SerializedName("user_name")
    val userName: String = "",

    @SerializedName("rating")
    val rating: Int = 5,

    @SerializedName("comment")
    val comment: String = "",

    @SerializedName("created_at")
    val createdAt: String = ""
) : Serializable
