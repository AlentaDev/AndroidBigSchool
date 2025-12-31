package com.alentadev.androidbigscool.domain.repository

import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.domain.model.PagedCharacters
import com.alentadev.androidbigscool.domain.result.Result

interface CharacterRepository {
    suspend fun getCharacter(id: Int): Result<Character>
    suspend fun getCharacters(page: Int): Result<PagedCharacters>
}

