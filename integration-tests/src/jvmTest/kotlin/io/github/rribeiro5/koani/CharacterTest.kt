package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.character.CharacterField
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CharacterTest : BaseIntegrationTest() {

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `get character details`() = runIntegrationTest { client ->
        val character = performRequest {
            client.character.getCharacterDetails(
                characterId = 66171,
                fields = listOf(CharacterField.ID, CharacterField.FIRST_NAME, CharacterField.NUM_FAVORITES)
            )
        }

        assertEquals(66171, character.id)
        assertNotNull(character.firstName)
        assertNotNull(character.numFavorites)
    }
}
