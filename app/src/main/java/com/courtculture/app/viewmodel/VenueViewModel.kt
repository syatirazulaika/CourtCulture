package com.courtculture.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.courtculture.app.data.model.Venue
import com.courtculture.app.util.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VenueViewModel : ViewModel() {

    private val _venues = MutableStateFlow<List<Venue>>(emptyList())
    val venues: StateFlow<List<Venue>> = _venues

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _selectedVenue = MutableStateFlow<Venue?>(null)
    val selectedVenue: StateFlow<Venue?> = _selectedVenue

    init {
        fetchVenues()
    }

    fun fetchVenues() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = SupabaseClient.client.postgrest
                    .from("venues")
                    .select()
                    .decodeList<Venue>()
                _venues.value = result
            } catch (e: Exception) {
                _errorMessage.value = "Gagal memuat venue: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectVenue(venue: Venue) {
        _selectedVenue.value = venue
    }
}