package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.character.Character
import io.github.rribeiro5.koani.character.CharacterField
import io.github.rribeiro5.koani.util.suspendResultOf

/**
 * Retrieves details for a specific character as a [Result].
 *
 * **Note:** This API is experimental because the character details endpoint (`GET characters/{character_id}`)
 * is undocumented on MyAnimeList and may change without notice.
 *
 * @param characterId The unique identifier of the character.
 * @param fields The list of optional fields to include in the response.
 * @return A [Result] containing the [Character] details.
 * @see [KoaniClient.Character.getCharacterDetails]
 */
@ExperimentalKoaniApi
public suspend fun KoaniClient.Character.getCharacterDetailsWithResult(
    characterId: Int,
    fields: List<CharacterField>? = null,
): Result<Character> = suspendResultOf {
    getCharacterDetails(characterId = characterId, fields = fields)
}
