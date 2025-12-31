package com.alentadev.androidbigscool.domain.model

/**
 * Domain model for a Simpsons character. Pure Kotlin, no Android dependencies.
 */
data class Character(
    val id: Int,
    val name: String,
    val occupation: String?,
    val age: Int?,
    val gender: Gender = Gender.UNKNOWN,
    val birthdate: String?,
    val status: String?,
    val portraitUrl: String?,
    val phrases: List<String>
)

