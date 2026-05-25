package com.courtculture.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val id: String = "",
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("venue_id")
    val venueId: String = "",
    @SerialName("booking_date")
    val bookingDate: String = "",
    @SerialName("start_time")
    val startTime: String = "",
    @SerialName("end_time")
    val endTime: String = "",
    @SerialName("total_price")
    val totalPrice: Double = 0.0,
    val status: String = "confirmed",
    @SerialName("created_at")
    val createdAt: String = "",
    val venues: Venue? = null
)