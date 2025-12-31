package com.alentadev.androidbigscool.domain.model

data class PagedCharacters(
    val characters: List<Character>,
    val currentPage: Int,
    val totalPages: Int,
    val hasMore: Boolean
)

