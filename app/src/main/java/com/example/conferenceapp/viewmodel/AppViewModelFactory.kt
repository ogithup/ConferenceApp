package com.example.conferenceapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.conferenceapp.data.ParticipantRepository

class AppViewModelFactory(
    private val repo: ParticipantRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(RegisterViewModel::class.java) ->
                RegisterViewModel(repo) as T

            modelClass.isAssignableFrom(VerifyViewModel::class.java) ->
                VerifyViewModel(repo) as T

            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
