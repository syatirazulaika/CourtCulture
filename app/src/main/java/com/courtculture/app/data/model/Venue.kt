package com.courtculture.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Venue(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val description: String = "",
    @SerialName("price_per_hour")
    val pricePerHour: Double = 0.0,
    @SerialName("image_url")
    val imageUrl: String = "",
    @SerialName("open_time")
    val openTime: String = "",
    @SerialName("close_time")
    val closeTime: String = "",
    @SerialName("created_at")
    val createdAt: String = ""
)