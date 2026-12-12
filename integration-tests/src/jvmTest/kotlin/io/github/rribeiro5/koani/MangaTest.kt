package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.Nsfw
import io.github.rribeiro5.koani.manga.MangaField
import io.github.rribeiro5.koani.manga.MangaRankingType
import io.github.rribeiro5.koani.manga.UserMangaListSortOption
import io.github.rribeiro5.koani.manga.UserMangaListStatusType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MangaTest : BaseIntegrationTest() {

    @Test
    fun `get manga list with defaults`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getMangaList(query = "Berserk")
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
    }

    @Test
    fun `get manga list with query and full list of fields`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getMangaList(
                query = "Monster",
                fields = MangaField.entries
            )
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
        val firstManga = response.data.first()
        assertNotNull(firstManga.synopsis)
        assertNotNull(firstManga.authors)
    }

    @Test
    fun `get manga list with nsfwEnabled`() = runIntegrationTest { client ->
        client.nsfwEnabled = true
        val response = performRequest {
            client.manga.getMangaList(
                query = "Nozoki Ana",
                fields = listOf(MangaField.NSFW)
            )
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
        assertTrue(response.data.any { it.nsfw in listOf(Nsfw.Gray, Nsfw.Black) })
    }

    @Test
    fun `get manga list with limit 3 and request next page`() = runIntegrationTest { client ->
        val limit = 3
        val firstPage = performRequest {
            client.manga.getMangaList(query = "Kingdom", limit = limit)
        }
        assertEquals(limit, firstPage.data.size)
        assertNotNull(firstPage.paging.nextOffset)

        val secondPage = performRequest {
            client.manga.getMangaList(
                query = "Kingdom",
                limit = limit,
                offset = firstPage.paging.nextOffset
            )
        }
        assertEquals(limit, secondPage.data.size)
        assertTrue(firstPage.data.first().id != secondPage.data.first().id)
    }

    @Test
    fun `get manga list and then request the details of the first returned manga`() = runIntegrationTest { client ->
        val list = performRequest {
            client.manga.getMangaList(query = "20th Century Boys", limit = 1)
        }
        val mangaId = list.data.first().id

        val detailsWithoutFields = performRequest {
            client.manga.getMangaDetails(mangaId)
        }
        assertNotNull(detailsWithoutFields)
        assertEquals(mangaId, detailsWithoutFields.id)

        val detailsWithFields = performRequest {
            client.manga.getMangaDetails(mangaId, fields = MangaField.entries)
        }
        assertNotNull(detailsWithFields)
        assertEquals(mangaId, detailsWithFields.id)
        assertNotNull(detailsWithFields.synopsis)
    }

    @Test
    fun `get manga ranking for one of the ranking types`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getMangaRanking(MangaRankingType.All)
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
    }

    @Test
    fun `get user manga list`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getUserMangaList(userName = "rafa_ribeiro1")
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
    }

    @Test
    fun `get user manga list for a status type`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getUserMangaList(userName = "rafa_ribeiro1", status = UserMangaListStatusType.Completed)
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
        // When unauthenticated (Client ID only), listStatus is omitted by the API
    }

    @Test
    fun `get user manga list with a sort option`() = runIntegrationTest { client ->
        val response = performRequest {
            client.manga.getUserMangaList(userName = "rafa_ribeiro1", sortOption = UserMangaListSortOption.Title)
        }
        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
    }

    @Test
    fun `get authenticated user manga list`() = runIntegrationTest(authenticated = true) { client ->
        val response = performRequest {
            client.manga.getUserMangaList()
        }

        assertNotNull(response)
        assertTrue(response.data.isNotEmpty())
    }

    @Test
    fun `update manga list status get details with status and delete item`() =
        runIntegrationTest(authenticated = true) { client ->
            val manga = performRequest {
                client.manga.getMangaList(query = "Naruto", limit = 1)
            }.data.first()
            var itemWasUpdated = false

            try {
                val updatedStatus = performRequest {
                    client.manga.updateUserMangaListStatus(
                        mangaId = manga.id,
                        status = UserMangaListStatusType.Reading,
                    )
                }
                itemWasUpdated = true

                assertEquals(UserMangaListStatusType.Reading, updatedStatus.status)

                val details = performRequest {
                    client.manga.getMangaDetails(manga.id, fields = MangaField.entries)
                }

                assertEquals(manga.id, details.id)
                val listStatus = assertNotNull(details.myListStatus)
                assertEquals(UserMangaListStatusType.Reading, listStatus.status)
            } finally {
                if (itemWasUpdated) {
                    performRequest {
                        client.manga.deleteUserMangaListItem(manga.id)
                    }
                }
            }
        }
}
