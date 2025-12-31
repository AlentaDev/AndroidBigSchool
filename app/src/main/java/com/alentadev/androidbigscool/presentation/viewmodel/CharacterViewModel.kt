package com.alentadev.androidbigscool.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alentadev.androidbigscool.domain.error.AppError
import com.alentadev.androidbigscool.domain.model.Gender
import com.alentadev.androidbigscool.domain.repository.CharacterRepository
import com.alentadev.androidbigscool.domain.result.Result
import com.alentadev.androidbigscool.presentation.state.CharacterUiEvent
import com.alentadev.androidbigscool.presentation.state.CharacterUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CharacterViewModel(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharacterUiState(isLoading = true))
    val uiState: StateFlow<CharacterUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<CharacterUiEvent>(replay = 0)
    val uiEvent: SharedFlow<CharacterUiEvent> = _uiEvent

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        _uiState.value = CharacterUiState(isLoading = true)
        viewModelScope.launch {
            when (val result = repository.getCharacters(page = 1)) {
                is Result.Success -> {
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        characters = result.data.characters,
                        errorMessage = null,
                        currentPage = result.data.currentPage,
                        totalPages = result.data.totalPages,
                        hasMorePages = result.data.hasMore
                    )
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun loadMoreCharacters() {
        val currentState = _uiState.value

        // No cargar si ya está cargando o no hay más páginas
        if (currentState.isLoadingMore || !currentState.hasMorePages) return

        _uiState.value = currentState.copy(isLoadingMore = true)

        viewModelScope.launch {
            val nextPage = currentState.currentPage + 1
            when (val result = repository.getCharacters(page = nextPage)) {
                is Result.Success -> {
                    _uiState.value = CharacterUiState(
                        isLoading = false,
                        characters = currentState.characters + result.data.characters,
                        errorMessage = null,
                        currentPage = result.data.currentPage,
                        totalPages = result.data.totalPages,
                        isLoadingMore = false,
                        hasMorePages = result.data.hasMore,
                        searchQuery = currentState.searchQuery,
                        selectedGender = currentState.selectedGender
                    )
                }
                is Result.Error -> {
                    _uiState.value = currentState.copy(isLoadingMore = false)
                    val message = getErrorMessage(result.error)
                    _uiEvent.emit(CharacterUiEvent.ShowSnackbar(message))
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onGenderSelected(gender: Gender?) {
        _uiState.value = _uiState.value.copy(selectedGender = gender)
    }

    private suspend fun handleError(error: AppError) {
        val message = getErrorMessage(error)
        _uiState.value = CharacterUiState(
            isLoading = false,
            characters = emptyList(),
            errorMessage = message
        )
        _uiEvent.emit(CharacterUiEvent.ShowSnackbar(message))
    }

    private fun getErrorMessage(error: AppError): String = when (error) {
        AppError.NetworkUnavailable -> "Sin conexión a internet"
        AppError.Timeout -> "Tiempo de espera agotado"
        is AppError.Http -> "Error HTTP ${error.code}"
        AppError.Parsing -> "Error al parsear datos"
        is AppError.Unknown -> error.causeMessage ?: "Error desconocido"
    }
}

