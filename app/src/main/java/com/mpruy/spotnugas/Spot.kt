package com.mpruy.spotnugas

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Spot(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("area")
    val area: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("min_order_price")
    val minOrderPrice: Int,

    @SerializedName("suasana")
    val suasana: String,

    @SerializedName("crowd_status")
    var crowdStatus: String,

    @SerializedName("wifi_speed")
    val wifiSpeed: String,

    @SerializedName("has_power_outlets")
    val hasPowerOutlets: Int,

    @SerializedName("has_fast_wifi")
    val hasFastWifi: Int,

    @SerializedName("has_mushola")
    val hasMushola: Int,

    @SerializedName("is_24_hours")
    val is24Hours: Int,

    @SerializedName("has_free_parking")
    val hasFreeParking: Int,

    @SerializedName("is_featured")
    val isFeatured: Int,

    @SerializedName("discount_voucher")
    val discountVoucher: String?,

    @SerializedName("image_url")
    val imageUrl: String?,

    @SerializedName("is_favorite")
    var isFavorite: Int,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("reviews")
    val reviews: ArrayList<Review>
) : Serializable
