package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.user.User
import io.github.rribeiro5.koani.user.UserField
import io.github.rribeiro5.koani.util.suspendResultOf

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
