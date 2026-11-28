package com.mpruy.spotnugas

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Spot(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String = "",

    @SerializedName("area")
    val area: String = "",

    @SerializedName("address")
    val address: String = "",

    @SerializedName("description")
    val description: String = "",

    @SerializedName("min_order_price")
    val minOrderPrice: Int = 0,

    @SerializedName("suasana")
    val suasana: String = "Santai",

    @SerializedName("crowd_status")
    var crowdStatus: String = "Sedang",

    @SerializedName("wifi_speed")
    val wifiSpeed: String = "50 Mbps",

    @SerializedName("has_power_outlets")
    val hasPowerOutlets: Int = 1,

    @SerializedName("has_fast_wifi")
    val hasFastWifi: Int = 1,

    @SerializedName("has_mushola")
    val hasMushola: Int = 0,

    @SerializedName("is_24_hours")
    val is24Hours: Int = 0,

    @SerializedName("has_free_parking")
    val hasFreeParking: Int = 0,

    @SerializedName("is_featured")
    val isFeatured: Int = 0,

    @SerializedName("discount_voucher")
    val discountVoucher: String? = null,

    @SerializedName("image_url")
    val imageUrl: String = "",

    @SerializedName("is_favorite")
    var isFavorite: Int = 0,

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("reviews")
    val reviews: ArrayList<Review> = arrayListOf()
) : Serializable