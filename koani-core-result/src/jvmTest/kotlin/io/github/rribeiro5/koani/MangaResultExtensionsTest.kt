package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.core.PagingData
import io.github.rribeiro5.koani.manga.Manga
import io.github.rribeiro5.koani.manga.MangaField
import io.github.rribeiro5.koani.manga.MangaRankingType
import io.github.rribeiro5.koani.manga.RankedManga
import io.github.rribeiro5.koani.manga.UserMangaListItem
import io.github.rribeiro5.koani.manga.UserMangaListSortOption
import io.github.rribeiro5.koani.manga.UserMangaListStatus
import io.github.rribeiro5.koani.manga.UserMangaListStatusType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class MangaResultExtensionsTest {

    @Test
    fun `getMangaListWithResult delegates all parameters`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val fields = listOf(MangaField.TITLE, MangaField.ID)
        val expected = PaginatedList(
            data = listOf(Manga(id = 1, title = "One")),
            paging = PagingData(limit = 3),
        )
        coEvery { manga.getMangaList(query = "query", limit = 3, offset = 6, fields = fields) } returns expected

        assertSame(
            expected,
            manga.getMangaListWithResult(query = "query", limit = 3, offset = 6, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            manga.getMangaList(query = "query", limit = 3, offset = 6, fields = fields)
        }
    }

    @Test
    fun `getMangaListWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.getMangaList() } throws exception

        val result = manga.getMangaListWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getMangaListWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.getMangaList() } throws exception

        val thrown = assertFailsWith<CancellationException> { manga.getMangaListWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `getMangaDetailsWithResult delegates all parameters`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val fields = listOf(MangaField.TITLE)
        val expected = Manga(id = 7, title = "Seven")
        coEvery { manga.getMangaDetails(mangaId = 7, fields = fields) } returns expected

        assertSame(expected, manga.getMangaDetailsWithResult(mangaId = 7, fields = fields).getOrThrow())

        coVerify(exactly = 1) { manga.getMangaDetails(mangaId = 7, fields = fields) }
    }

    @Test
    fun `getMangaDetailsWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.getMangaDetails(mangaId = 7) } throws exception

        val result = manga.getMangaDetailsWithResult(mangaId = 7)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getMangaDetailsWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.getMangaDetails(mangaId = 7) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            manga.getMangaDetailsWithResult(mangaId = 7)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `getMangaRankingWithResult delegates all parameters`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val fields = listOf(MangaField.RANK)
        val expected = PaginatedList(
            data = listOf(RankedManga(Manga(id = 1, title = "One"), rank = 1)),
            paging = PagingData(limit = 2),
        )
        coEvery {
            manga.getMangaRanking(
                rankingType = MangaRankingType.Manga,
                limit = 2,
                offset = 4,
                fields = fields,
            )
        } returns expected

        assertSame(
            expected,
            manga.getMangaRankingWithResult(
                rankingType = MangaRankingType.Manga,
                limit = 2,
                offset = 4,
                fields = fields,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            manga.getMangaRanking(
                rankingType = MangaRankingType.Manga,
                limit = 2,
                offset = 4,
                fields = fields,
            )
        }
    }

    @Test
    fun `getMangaRankingWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.getMangaRanking(rankingType = MangaRankingType.Manga) } throws exception

        val result = manga.getMangaRankingWithResult(rankingType = MangaRankingType.Manga)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getMangaRankingWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.getMangaRanking(rankingType = MangaRankingType.Manga) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            manga.getMangaRankingWithResult(rankingType = MangaRankingType.Manga)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `getUserMangaListWithResult delegates all parameters`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val expected = PaginatedList(
            data = listOf(UserMangaListItem(manga = Manga(id = 1, title = "One"))),
            paging = PagingData(limit = 2),
        )
        coEvery {
            manga.getUserMangaList(
                userName = "someone",
                status = UserMangaListStatusType.Completed,
                sortOption = UserMangaListSortOption.Score,
                limit = 2,
                offset = 3,
            )
        } returns expected

        assertSame(
            expected,
            manga.getUserMangaListWithResult(
                userName = "someone",
                status = UserMangaListStatusType.Completed,
                sortOption = UserMangaListSortOption.Score,
                limit = 2,
                offset = 3,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            manga.getUserMangaList(
                userName = "someone",
                status = UserMangaListStatusType.Completed,
                sortOption = UserMangaListSortOption.Score,
                limit = 2,
                offset = 3,
            )
        }
    }

    @Test
    fun `getUserMangaListWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.getUserMangaList() } throws exception

        val result = manga.getUserMangaListWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getUserMangaListWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.getUserMangaList() } throws exception

        val thrown = assertFailsWith<CancellationException> { manga.getUserMangaListWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `updateUserMangaListStatusWithResult delegates all parameters`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val expected = mockk<UserMangaListStatus>()
        val tags = listOf("favorite")
        coEvery {
            manga.updateUserMangaListStatus(
                mangaId = 7,
                status = UserMangaListStatusType.Completed,
                isRereading = true,
                score = 9,
                numVolumesRead = 4,
                numChaptersRead = 20,
                priority = 1,
                numTimesReread = 2,
                rereadValue = 5,
                tags = tags,
                comments = "great",
            )
        } returns expected

        assertSame(
            expected,
            manga.updateUserMangaListStatusWithResult(
                mangaId = 7,
                status = UserMangaListStatusType.Completed,
                isRereading = true,
                score = 9,
                numVolumesRead = 4,
                numChaptersRead = 20,
                priority = 1,
                numTimesReread = 2,
                rereadValue = 5,
                tags = tags,
                comments = "great",
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            manga.updateUserMangaListStatus(
                mangaId = 7,
                status = UserMangaListStatusType.Completed,
                isRereading = true,
                score = 9,
                numVolumesRead = 4,
                numChaptersRead = 20,
                priority = 1,
                numTimesReread = 2,
                rereadValue = 5,
                tags = tags,
                comments = "great",
            )
        }
    }

    @Test
    fun `updateUserMangaListStatusWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.updateUserMangaListStatus(mangaId = 7) } throws exception

        val result = manga.updateUserMangaListStatusWithResult(mangaId = 7)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `updateUserMangaListStatusWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.updateUserMangaListStatus(mangaId = 7) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            manga.updateUserMangaListStatusWithResult(mangaId = 7)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `deleteUserMangaListItemWithResult delegates manga ID`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        coEvery { manga.deleteUserMangaListItem(mangaId = 7) } returns Unit

        assertSame(Unit, manga.deleteUserMangaListItemWithResult(mangaId = 7).getOrThrow())

        coVerify(exactly = 1) { manga.deleteUserMangaListItem(mangaId = 7) }
    }

    @Test
    fun `deleteUserMangaListItemWithResult returns delegate exception as failure`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { manga.deleteUserMangaListItem(mangaId = 7) } throws exception

        val result = manga.deleteUserMangaListItemWithResult(mangaId = 7)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `deleteUserMangaListItemWithResult propagates cancellation`() = runTest {
        val manga = mockk<KoaniClient.Manga>()
        val exception = CancellationException("Cancelled")
        coEvery { manga.deleteUserMangaListItem(mangaId = 7) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            manga.deleteUserMangaListItemWithResult(mangaId = 7)
        }

        assertSame(exception, thrown)
    }
}
