package com.alentadev.androidbigscool.data.mapper

import android.util.Log
import com.alentadev.androidbigscool.data.remote.dto.CharacterDto
import com.alentadev.androidbigscool.domain.model.Character

private const val BASE_IMAGE_URL = "https://cdn.thesimpsonsapi.com/500"
private const val TAG = "CharacterMapper"

fun CharacterDto.toDomain(): Character {
    val fullImageUrl = portraitPath?.let { path ->
        val url = "$BASE_IMAGE_URL$path"
        Log.d(TAG, "Character: $name, portrait_path: $path, full URL: $url")
        url
    }

    return Character(
        id = id,
        name = name,
        occupation = occupation,
        age = age,
        gender = gender,
        birthdate = birthdate,
        status = status,
        portraitUrl = fullImageUrl,
        phrases = phrases
    )
}

