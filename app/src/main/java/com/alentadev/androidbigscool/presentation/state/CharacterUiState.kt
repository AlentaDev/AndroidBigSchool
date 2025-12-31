package com.alentadev.androidbigscool.presentation.state

import com.alentadev.androidbigscool.domain.model.Character

data class CharacterUiState(
    val isLoading: Boolean = false,
    val character: Character? = null,
    val errorMessage: String? = null
)

