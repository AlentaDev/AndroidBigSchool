package com.alentadev.androidbigscool.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CharacterDto(
    val id: Int,
    val name: String,
    val occupation: String?,
    val age: Int?,
    val gender: String?,
    val birthdate: String?,
    val status: String?,
    @SerializedName("portrait_path") val portraitPath: String?,
    val phrases: List<String> = emptyList()
)

