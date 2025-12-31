package com.alentadev.androidbigscool.data.remote.dto

data class PagedResponseDto<T>(
    val count: Int,
    val next: String?,
    val prev: String?,
    val pages: Int,
    val results: List<T>
)

