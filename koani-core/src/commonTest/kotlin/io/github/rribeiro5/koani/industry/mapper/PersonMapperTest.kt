package io.github.rribeiro5.koani.industry.mapper

import io.github.rribeiro5.koani.ExperimentalKoaniApi
import io.github.rribeiro5.koani.core.dto.PictureResponse
import io.github.rribeiro5.koani.industry.dto.PersonResponse
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalKoaniApi::class)
class PersonMapperTest {

    @Test
    fun `PersonResponse toDomain should map all fields`() {
        val response = PersonResponse(
            id = 34785,
            firstName = "Rie",
            lastName = "Takahashi",
            alternativeNames = listOf("Rieri", "Rii-chan"),
            numFavorites = 63417,
            mainPicture = PictureResponse(
                medium = "https://cdn.myanimelist.net/images/voiceactors/3/86541.jpg",
            ),
            birthday = "1994-02-27",
            more = "Birthplace: Saitama Prefecture, Japan",
        )

        val domain = response.toDomain()

        assertEquals(34785, domain.id)
        assertEquals("Rie", domain.firstName)
        assertEquals("Takahashi", domain.lastName)
        assertEquals(listOf("Rieri", "Rii-chan"), domain.alternativeNames)
        assertEquals(63417, domain.numFavorites)
        assertEquals("https://cdn.myanimelist.net/images/voiceactors/3/86541.jpg", domain.mainPicture?.medium)
        assertEquals(LocalDate(1994, 2, 27), domain.birthday)
        assertEquals("Birthplace: Saitama Prefecture, Japan", domain.more)
    }

    @Test
    fun `PersonResponse toDomain should map minimal fields`() {
        val domain = PersonResponse(id = 34785).toDomain()

        assertEquals(34785, domain.id)
        assertNull(domain.firstName)
        assertNull(domain.lastName)
        assertNull(domain.alternativeNames)
        assertNull(domain.numFavorites)
        assertNull(domain.mainPicture)
        assertNull(domain.birthday)
        assertNull(domain.more)
    }
}
