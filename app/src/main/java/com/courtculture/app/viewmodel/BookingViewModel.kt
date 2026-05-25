package com.courtculture.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.courtculture.app.data.model.Booking
import com.courtculture.app.util.SupabaseClient
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _bookingSuccess = MutableStateFlow(false)
    val bookingSuccess: StateFlow<Boolean> = _bookingSuccess

    fun createBooking(
        venueId: String,
        bookingDate: String,
        startTime: String,
        endTime: String,
        totalPrice: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = SupabaseClient.client.gotrue.currentUserOrNull()?.id ?: return@launch
                val booking = Booking(
                    userId = userId,
                    venueId = venueId,
                    bookingDate = bookingDate,
                    startTime = startTime,
                    endTime = endTime,
                    totalPrice = totalPrice,
                    status = "confirmed"
                )
                SupabaseClient.client.postgrest.from("bookings").insert(booking)
                _bookingSuccess.value = true
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Booking gagal: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchMyBookings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = SupabaseClient.client.gotrue.currentUserOrNull()?.id ?: return@launch

                val bookingList = SupabaseClient.client.postgrest
                    .from("bookings")
                    .select()
                    .decodeList<Booking>()
                    .filter { it.userId == userId }

                val venueList = SupabaseClient.client.postgrest
                    .from("venues")
                    .select()
                    .decodeList<com.courtculture.app.data.model.Venue>()

                val result = bookingList.map { booking ->
                    val venue = venueList.firstOrNull { v -> v.id == booking.venueId }
                    Booking(
                        id = booking.id,
                        userId = booking.userId,
                        venueId = booking.venueId,
                        bookingDate = booking.bookingDate,
                        startTime = booking.startTime,
                        endTime = booking.endTime,
                        totalPrice = booking.totalPrice,
                        status = booking.status,
                        createdAt = booking.createdAt,
                        venues = venue
                    )
                }

                _bookings.value = result
            } catch (e: Exception) {
                _errorMessage.value = "Gagal memuat riwayat: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetBookingSuccess() {
        _bookingSuccess.value = false
    }
}