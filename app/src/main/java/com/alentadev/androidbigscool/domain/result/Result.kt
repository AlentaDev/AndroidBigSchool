package com.alentadev.androidbigscool.domain.result

import com.alentadev.androidbigscool.domain.error.AppError

/**
 * Simple Result wrapper to avoid throwing exceptions to UI.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: AppError) : Result<Nothing>()
}

