package com.example.conferenceapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conferenceapp.data.ParticipantEntity
import com.example.conferenceapp.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val userIdText: String = "",
    val fullName: String = "",
    val title: String = "Student",
    val regType: Int = 3,
    val photoUri: String? = null,
    val message: String? = null
)

class RegisterViewModel(private val repo: ParticipantRepository) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state = _state.asStateFlow()

    fun updateUserId(v: String) { _state.value = _state.value.copy(userIdText = v) }
    fun updateFullName(v: String) { _state.value = _state.value.copy(fullName = v) }
    fun updateTitle(v: String) { _state.value = _state.value.copy(title = v) }
    fun updateRegType(v: Int) { _state.value = _state.value.copy(regType = v) }
    fun updatePhotoUri(v: String?) { _state.value = _state.value.copy(photoUri = v) }

    fun register() {
        val s = _state.value
        val id = s.userIdText.toIntOrNull()
        if (id == null) {
            _state.value = s.copy(message = "User ID geçerli bir sayı olmalı.")
            return
        }
        if (s.fullName.isBlank()) {
            _state.value = s.copy(message = "Ad Soyad boş olamaz.")
            return
        }

        viewModelScope.launch {
            try {
                repo.register(
                    ParticipantEntity(
                        userId = id,
                        fullName = s.fullName.trim(),
                        title = s.title,
                        regType = s.regType,
                        photoUri = s.photoUri
                    )
                )
                _state.value = s.copy(message = "Kayıt başarılı")
            } catch (e: Exception) {
                _state.value = s.copy(message = "Kayıt başarısız: ${e.message}")
            }
        }
    }
}
