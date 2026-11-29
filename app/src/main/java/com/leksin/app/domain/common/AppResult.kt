package com.leksin.app.domain.common

import com.leksin.app.domain.model.ProblemDetail

sealed interface AppResult<out T> {
    data class Success<T>(
        val data: T,
    ) : AppResult<T>

    data class Error(
        val statusCode: Int,
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
        val problemDetail: ProblemDetail? = null,
        val retryAfterSeconds: Long? = null,
    ) : AppResult<Nothing>

    data class Exception(
        val message: String,
    ) : AppResult<Nothing>
}