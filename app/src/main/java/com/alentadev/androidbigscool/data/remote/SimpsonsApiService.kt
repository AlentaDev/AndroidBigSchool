package com.alentadev.androidbigscool.data.remote

import com.alentadev.androidbigscool.data.remote.dto.CharacterDto
import com.alentadev.androidbigscool.data.remote.dto.PagedResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SimpsonsApiService {
    @GET("characters/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto

    @GET("characters")
    suspend fun getCharacters(@Query("page") page: Int? = null): PagedResponseDto<CharacterDto>
}

