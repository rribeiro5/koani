package io.github.rribeiro5.koani.character.mapper

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.anime.dto.AnimeNodeResponse
import io.github.rribeiro5.koani.character.dto.CharacterAnimeographyResponse
import io.github.rribeiro5.koani.character.dto.CharacterResponse
import io.github.rribeiro5.koani.core.dto.PictureResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalKoaniApi::class)
class CharacterMapperTest {

    @Test
    fun `CharacterResponse toDomain should map all fields`() {
        val response = CharacterResponse(
            id = 66171,
            firstName = "Kyouko",
            lastName = "Hori",
            alternativeName = "",
            mainPicture = PictureResponse("https://cdn.myanimelist.net/images/characters/16/318188.jpg", null),
            biography = "Age: 17",
            numFavorites = 13026,
            animeography = listOf(
                CharacterAnimeographyResponse(
                    node = AnimeNodeResponse(14753, "Hori-san to Miyamura-kun", PictureResponse("med", "large")),
                    role = "Main"
                )
            ),
            pictures = listOf(PictureResponse("https://cdn.myanimelist.net/images/characters/13/187581.jpg", null))
        )

        val domain = response.toDomain()

        assertEquals(66171, domain.id)
        assertEquals("Kyouko", domain.firstName)
        assertEquals("Hori", domain.lastName)
        assertEquals("", domain.alternativeName)
        assertNotNull(domain.mainPicture)
        assertEquals("https://cdn.myanimelist.net/images/characters/16/318188.jpg", domain.mainPicture.medium)
        assertEquals("Age: 17", domain.biography)
        assertEquals(13026, domain.numFavorites)
        assertEquals(1, domain.animeography?.size)
        assertEquals(14753, domain.animeography?.get(0)?.node?.id)
        assertEquals("Main", domain.animeography?.get(0)?.role)
        assertEquals(1, domain.pictures?.size)
    }

    @Test
    fun `CharacterResponse toDomain should map minimal fields`() {
        val response = CharacterResponse(id = 66171)
        val domain = response.toDomain()

        assertEquals(66171, domain.id)
        assertNull(domain.firstName)
        assertNull(domain.lastName)
        assertNull(domain.mainPicture)
        assertNull(domain.animeography)
        assertNull(domain.pictures)
    }
}
