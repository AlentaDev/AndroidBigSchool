package com.alentadev.androidbigscool.data.repository

import com.alentadev.androidbigscool.data.mapper.toDomain
import com.alentadev.androidbigscool.data.network.ConnectivityChecker
import com.alentadev.androidbigscool.data.remote.SimpsonsApiClient
import com.alentadev.androidbigscool.domain.error.AppError
import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.domain.model.PagedCharacters
import com.alentadev.androidbigscool.domain.repository.CharacterRepository
import com.alentadev.androidbigscool.domain.result.Result
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class CharacterRepositoryImpl(
    private val connectivityChecker: ConnectivityChecker,
    private val api: SimpsonsApiClient = SimpsonsApiClient
) : CharacterRepository {

    override suspend fun getCharacter(id: Int): Result<Character> {
        if (!connectivityChecker.isOnline()) {
            return Result.Error(AppError.NetworkUnavailable)
        }
        return safeApiCall {
            api.api.getCharacter(id).toDomain()
        }
    }

    override suspend fun getCharacters(page: Int): Result<PagedCharacters> {
        if (!connectivityChecker.isOnline()) {
            return Result.Error(AppError.NetworkUnavailable)
        }
        return safeApiCall {
            val response = api.api.getCharacters(page)
            PagedCharacters(
                characters = response.results.map { it.toDomain() },
                currentPage = page,
                totalPages = response.pages,
                hasMore = response.next != null
            )
        }
    }

    private inline fun <T> safeApiCall(block: () -> T): Result<T> =
        try {
            Result.Success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (io: IOException) {
            Result.Error(AppError.Timeout)
        } catch (http: HttpException) {
            Result.Error(AppError.Http(http.code(), http.message()))
        } catch (parse: JsonSyntaxException) {
            Result.Error(AppError.Parsing)
        } catch (e: Exception) {
            Result.Error(AppError.Unknown(e.message))
        }
}
