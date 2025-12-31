package com.alentadev.androidbigscool.domain.error

/**
 * Domain-level errors that UI can render. No Android dependencies allowed.
 */
sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Timeout : AppError
    data class Http(val code: Int, val message: String?) : AppError
    data object Parsing : AppError
    data class Unknown(val causeMessage: String?) : AppError
}

