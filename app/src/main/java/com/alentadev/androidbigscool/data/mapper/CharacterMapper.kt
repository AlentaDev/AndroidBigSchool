package com.alentadev.androidbigscool.data.mapper

import com.alentadev.androidbigscool.data.remote.dto.CharacterDto
import com.alentadev.androidbigscool.domain.model.Character

private const val BASE_IMAGE_URL = "https://thesimpsonsapi.com"

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    occupation = occupation,
    age = age,
    gender = gender,
    birthdate = birthdate,
    status = status,
    portraitUrl = portraitPath?.let { "$BASE_IMAGE_URL$it" },
    phrases = phrases
)

