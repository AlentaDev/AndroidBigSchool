package com.alentadev.androidbigscool.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alentadev.androidbigscool.domain.repository.CharacterRepository
import com.alentadev.androidbigscool.domain.result.Result
import com.alentadev.androidbigscool.presentation.state.CharacterUiEvent
import com.alentadev.androidbigscool.presentation.state.CharacterUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class CharacterViewModel(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterUiState(isLoading = false))
    val uiState: StateFlow<CharacterUiState> = _uiState

    private val _uiEvent = Channel<CharacterUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadCharacter(1)
    }

    fun loadCharacter(id: Int) {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.getCharacter(id)) {
                is Result.Success -> {
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        character = result.data,
                        errorMessage = null
                    )
                }
                is Result.Error -> {
                    val message = when (result.error) {
                        com.alentadev.androidbigscool.domain.error.AppError.NetworkUnavailable -> "Sin conexión a internet"
                        com.alentadev.androidbigscool.domain.error.AppError.Timeout -> "Tiempo de espera agotado"
                        is com.alentadev.androidbigscool.domain.error.AppError.Http -> "Error HTTP ${'$'}{result.error.code}"
                        com.alentadev.androidbigscool.domain.error.AppError.Parsing -> "Error al parsear datos"
                        is com.alentadev.androidbigscool.domain.error.AppError.Unknown -> result.error.causeMessage ?: "Error desconocido"
                    }
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        character = null,
                        errorMessage = message
                    )
                    _uiEvent.send(CharacterUiEvent.ShowSnackbar(message))
                }
            }
        }
    }
}

