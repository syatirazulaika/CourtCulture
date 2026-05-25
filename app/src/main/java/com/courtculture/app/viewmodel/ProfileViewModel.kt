package com.courtculture.app.viewmodel

import android.net.Uri
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.courtculture.app.data.model.Profile
import com.courtculture.app.util.SupabaseClient
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> = _profile

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun fetchProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = SupabaseClient.client.gotrue.currentUserOrNull()?.id ?: return@launch
                val result = SupabaseClient.client.postgrest
                    .from("profiles")
                    .select {
                        Profile::id eq userId
                    }
                    .decodeSingle<Profile>()
                _profile.value = result
            } catch (e: Exception) {
                _errorMessage.value = "Gagal memuat profil: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadAvatar(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = SupabaseClient.client.gotrue.currentUserOrNull()?.id ?: return@launch
                val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return@launch
                val fileName = "avatar_$userId.jpg"

                SupabaseClient.client.storage
                    .from("avatars")
                    .upload(fileName, bytes, upsert = true)

                val publicUrl = SupabaseClient.client.storage
                    .from("avatars")
                    .publicUrl(fileName)

                SupabaseClient.client.postgrest
                    .from("profiles")
                    .update(mapOf("avatar_url" to publicUrl)) {
                        Profile::id eq userId
                    }

                _profile.value = _profile.value?.copy(avatarUrl = publicUrl)
            } catch (e: Exception) {
                _errorMessage.value = "Upload gagal: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}