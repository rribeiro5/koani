package io.github.rribeiro5.koani.util

import io.github.rribeiro5.koani.error.UnauthorizedException

/**
 * Throws an [UnauthorizedException] with the result of calling [lazyMessage]
 * if the [accessToken] is not present
 */
internal fun requireAuth(accessToken: String?, lazyMessage: () -> String) {
    if (accessToken.isNullOrBlank()) {
        val message = lazyMessage()
        throw UnauthorizedException(
            error = null,
            apiMessage = message,
        )
    }
}
