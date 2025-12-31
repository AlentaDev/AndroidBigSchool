package com.alentadev.androidbigscool.presentation.state

import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.domain.model.Gender

data class CharacterUiState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 0,
    val isLoadingMore: Boolean = false,
    val hasMorePages: Boolean = true,
    val searchQuery: String = "",
    val selectedGender: Gender? = null
)

