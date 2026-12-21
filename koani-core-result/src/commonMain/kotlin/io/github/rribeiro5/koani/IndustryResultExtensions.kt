package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.industry.Person
import io.github.rribeiro5.koani.industry.PersonField
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Retrieves details for a specific industry person as a [Result].
 *
 * **Note:** This API is experimental because the person details endpoint (`GET people/{person_id}`)
 * is undocumented on MyAnimeList and may change without notice.
 *
 * @param personId The unique identifier of the person.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing the [Person] details.
 * @see [KoaniClient.Industry.getPersonDetails]
 */
@ExperimentalKoaniApi
public suspend fun KoaniClient.Industry.getPersonDetailsWithResult(
    personId: Int,
    fields: List<PersonField>? = null,
): Result<Person> = suspendResultOf {
    getPersonDetails(personId = personId, fields = fields)
}
