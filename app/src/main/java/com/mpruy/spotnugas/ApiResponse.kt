package com.mpruy.spotnugas

import com.google.gson.annotations.SerializedName

data class SpotListResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("total")
    val total: Int,

    @SerializedName("data")
    val data: List<Spot>
)

data class BaseApiResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String
)
