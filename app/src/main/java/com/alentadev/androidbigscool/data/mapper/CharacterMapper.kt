package com.alentadev.androidbigscool.data.mapper

import android.util.Log
import com.alentadev.androidbigscool.data.remote.dto.CharacterDto
import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.domain.model.Gender

private const val BASE_IMAGE_URL = "https://cdn.thesimpsonsapi.com/500"
private const val TAG = "CharacterMapper"

fun CharacterDto.toDomain(): Character {
    val fullImageUrl = portraitPath?.let { path ->
        val url = "$BASE_IMAGE_URL$path"
        Log.d(TAG, "Character: $name, portrait_path: $path, full URL: $url")
        url
    }

    // Mapear string de género a enum (case-insensitive)
    val mappedGender = gender?.uppercase()?.let { genderStr ->
        when (genderStr) {
            "MALE" -> Gender.MALE
            "FEMALE" -> Gender.FEMALE
            else -> Gender.UNKNOWN
        }
    } ?: Gender.UNKNOWN

    return Character(
        id = id,
        name = name,
        occupation = occupation,
        age = age,
        gender = mappedGender,
        birthdate = birthdate,
        status = status,
        portraitUrl = fullImageUrl,
        phrases = phrases
    )
}

