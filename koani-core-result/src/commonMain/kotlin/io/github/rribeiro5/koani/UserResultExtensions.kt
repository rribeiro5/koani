package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.user.User
import io.github.rribeiro5.koani.user.UserField
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Retrieves the authenticated user's friends.
 *
 * **Note:** This API is experimental because the friends endpoint (`GET users/@me/friends`)
 * is undocumented on MyAnimeList and may change without notice. Currently, only "@me" is supported.
 *
 * @param userName The username. Defaults to "@me" for the authenticated user.
 * @param limit The maximum number of results to return.
 * @param offset The number of results to skip.
 * @param fields The optional fields to include in each user response.
 * @return A [Result] containing a [PaginatedList] of [User] items.
 * @see [KoaniClient.User.getFriends]
 */
@ExperimentalKoaniApi
public suspend fun KoaniClient.User.getFriendsWithResult(
    userName: String = "@me",
    limit: Int? = null,
    offset: Int? = null,
    fields: List<UserField>? = null,
): Result<PaginatedList<User>> = suspendResultOf {
    getFriends(userName = userName, limit = limit, offset = offset, fields = fields)
}

/**
 * Retrieves details for a specific user.
 *
 * **Note:** As of the current MAL API v2 implementation, only "@me" is supported.
 *
 * @param userName The username. Defaults to "@me" for the authenticated user.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing the [User] details.
 * @see [KoaniClient.User.getUserDetails]
 * @see <a href="https://myanimelist.net/apiconfig/references/api/v2#operation/users_user_id_get">Get user information</a>
 */
public suspend fun KoaniClient.User.getUserDetailsWithResult(
    userName: String = "@me",
    fields: List<UserField>? = null,
): Result<User> = suspendResultOf {
    getUserDetails(userName = userName, fields = fields)
}
