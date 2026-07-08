package com.minesentry.lib

import com.minesentry.lib.model.ErrorResponse

open class MineSentryException(
    message: String,
    val statusCode: Int,
    val error: ErrorResponse? = null,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

/**
 * MineSentry API でリソースが見つからなかった場合にスローされる例外
 * 例）処罰の詳細が取得できなかった場合
 */
class MineSentryNotFoundException(
    message: String,
    error: ErrorResponse? = null,
) : MineSentryException(message, 404, error)
