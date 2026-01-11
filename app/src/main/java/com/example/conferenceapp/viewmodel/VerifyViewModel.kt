package com.example.conferenceapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.conferenceapp.data.ParticipantEntity
import com.example.conferenceapp.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class VerifyColor { Neutral, Red, Green, Blue, Orange }

data class VerifyUiState(
    val searchIdText: String = "",
    val found: ParticipantEntity? = null,
    val message: String? = null,
    val bgColor: VerifyColor = VerifyColor.Neutral
)

class VerifyViewModel(private val repo: ParticipantRepository) : ViewModel() {

    private val _state = MutableStateFlow(VerifyUiState())
    val state = _state.asStateFlow()

    fun updateSearchId(v: String) { _state.value = _state.value.copy(searchIdText = v) }

    fun verify() {
        val id = _state.value.searchIdText.toIntOrNull()
        if (id == null) {
            _state.value = _state.value.copy(
                message = "ID sayı olmalı.",
                found = null,
                bgColor = VerifyColor.Red
            )
            return
        }

        viewModelScope.launch {
            val p = repo.findById(id)
            if (p == null) {
                _state.value = _state.value.copy(
                    found = null,
                    message = "User Not Found",
                    bgColor = VerifyColor.Red
                )
            } else {
                val c = when (p.regType) {
                    1 -> VerifyColor.Green
                    2 -> VerifyColor.Blue
                    else -> VerifyColor.Orange
                }
                _state.value = _state.value.copy(
                    found = p,
                    message = "User Found",
                    bgColor = c
                )
            }
        }
    }
}
