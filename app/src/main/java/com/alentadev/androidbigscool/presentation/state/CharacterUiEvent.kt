package com.alentadev.androidbigscool.presentation.state

sealed interface CharacterUiEvent {
    data class ShowSnackbar(val message: String) : CharacterUiEvent
}

