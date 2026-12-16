package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.auth.Session
import io.github.rribeiro5.koani.util.resultOf
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Builds a MyAnimeList OAuth authorization URL using the PKCE `plain` method.
 *
 * The caller must retain [codeVerifier] and [state] for the callback. MyAnimeList
 * currently supports only the `plain` PKCE challenge method.
 *
 * @param redirectUri The redirect URI registered with MyAnimeList, or `null`.
 * @param codeVerifier The PKCE verifier to use for this authorization request.
 * @param state Optional CSRF-protection state to validate when handling the callback.
 * @return A [Result] containing the MyAnimeList authorization URL.
 * @see [KoaniClient.Auth.buildAuthorizationUrl]
 */
public fun KoaniClient.Auth.buildAuthorizationUrlWithResult(
    redirectUri: String?,
    codeVerifier: String,
    state: String? = null,
): Result<String> = resultOf {
    buildAuthorizationUrl(
        redirectUri = redirectUri,
        codeVerifier = codeVerifier,
        state = state,
    )
}

/**
 * Authenticates the user using an authorization code.
 *
 * @param authorizationCode The authorization code obtained from MyAnimeList.
 * @param codeVerifier The PKCE code verifier.
 * @param redirectUri The redirect URI used during the authorization request.
 * @return A [Result] containing the [Session] with the new tokens.
 * @see [KoaniClient.Auth.authenticate]
 * @see <a href="https://myanimelist.net/apiconfig/references/authorization#step-6-exchange-authorization-code-for-refresh-and-access-tokens">Token Exchange Endpoint</a>
 */
public suspend fun KoaniClient.Auth.authenticateWithResult(
    authorizationCode: String,
    codeVerifier: String,
    redirectUri: String? = null,
): Result<Session> = suspendResultOf {
    authenticate(
        authorizationCode = authorizationCode,
        codeVerifier = codeVerifier,
        redirectUri = redirectUri,
    )
}

/**
 * Authenticates the user using the redirect URI returned by MyAnimeList.
 *
 * The [redirectUri] and [codeVerifier] must be the same values used to build the
 * authorization URL. When a state was included in that URL, pass its original
 * value as [expectedState]; the returned state is checked before exchanging the code.
 *
 * @param callbackUri The complete redirect URI received from MyAnimeList.
 * @param codeVerifier The PKCE verifier used to build the authorization URL.
 * @param redirectUri The original redirect URI, or `null` if none was sent.
 * @param expectedState The state sent in the authorization request, or `null` if omitted.
 * @return A [Result] containing the [Session] with the new tokens.
 * @see [KoaniClient.Auth.authenticate]
 * @see <a href="https://myanimelist.net/apiconfig/references/authorization#step-6-exchange-authorization-code-for-refresh-and-access-tokens">Token Exchange Endpoint</a>
 */
public suspend fun KoaniClient.Auth.authenticateWithResult(
    callbackUri: String,
    codeVerifier: String,
    redirectUri: String?,
    expectedState: String?,
): Result<Session> = suspendResultOf {
    authenticate(
        callbackUri = callbackUri,
        codeVerifier = codeVerifier,
        redirectUri = redirectUri,
        expectedState = expectedState,
    )
}

/**
 * Refreshes the authentication tokens.
 *
 * @return A [Result] containing the [Session] with the new tokens.
 * @see [KoaniClient.Auth.refreshTokens]
 * @see <a href="https://myanimelist.net/apiconfig/references/authorization#refreshing-an-access-token">Token Refresh Endpoint</a>
 */
public suspend fun KoaniClient.Auth.refreshTokensWithResult(): Result<Session> =
    suspendResultOf { refreshTokens() }

/**
 * Refreshes the authentication tokens.
 *
 * @param refreshToken The refresh token to use. If null, the one from [tokenManager] is used.
 * @return A [Result] containing the [Session] with the new tokens.
 * @see [KoaniClient.Auth.refreshTokens]
 * @see <a href="https://myanimelist.net/apiconfig/references/authorization#refreshing-an-access-token">Token Refresh Endpoint</a>
 */
public suspend fun KoaniClient.Auth.refreshTokensWithResult(
    refreshToken: String?,
): Result<Session> = suspendResultOf {
    refreshTokens(refreshToken = refreshToken)
}

/**
 * Logs out the user by clearing the stored tokens.
 *
 * @return A [Result] containing [Unit].
 * @see [KoaniClient.Auth.logout]
 */
public fun KoaniClient.Auth.logoutWithResult(): Result<Unit> = resultOf {
    logout()
}
