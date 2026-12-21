package io.github.rribeiro5.koani

import io.github.rribeiro5.koani.anime.Anime
import io.github.rribeiro5.koani.anime.AnimeCharacter
import io.github.rribeiro5.koani.anime.AnimeField
import io.github.rribeiro5.koani.character.Character
import io.github.rribeiro5.koani.character.CharacterField
import io.github.rribeiro5.koani.anime.AnimeRankingType
import io.github.rribeiro5.koani.anime.RankedAnime
import io.github.rribeiro5.koani.anime.Season
import io.github.rribeiro5.koani.anime.SeasonalAnimeSort
import io.github.rribeiro5.koani.anime.UserAnimeListItem
import io.github.rribeiro5.koani.anime.UserAnimeListSortOption
import io.github.rribeiro5.koani.anime.UserAnimeListStatus
import io.github.rribeiro5.koani.anime.UserAnimeListStatusType
import io.github.rribeiro5.koani.core.PaginatedList
import io.github.rribeiro5.koani.core.PagingData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class AnimeResultExtensionsTest {

    @Test
    fun `getAnimeListWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(AnimeField.TITLE, AnimeField.ID)
        val expected = PaginatedList(
            data = listOf(Anime(id = 1, title = "One")),
            paging = PagingData(limit = 3),
        )
        coEvery { anime.getAnimeList(query = "query", limit = 3, offset = 6, fields = fields) } returns expected

        assertSame(
            expected,
            anime.getAnimeListWithResult(query = "query", limit = 3, offset = 6, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.getAnimeList(query = "query", limit = 3, offset = 6, fields = fields)
        }
    }

    @Test
    fun `getAnimeListWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getAnimeList() } throws exception

        val result = anime.getAnimeListWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getAnimeListWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getAnimeList() } throws exception

        val thrown = assertFailsWith<CancellationException> { anime.getAnimeListWithResult() }

        assertSame(exception, thrown)
    }

    @OptIn(ExperimentalKoaniApi::class)
    @Test
    fun `getAnimeCharactersWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(CharacterField.FIRST_NAME, CharacterField.BIOGRAPHY)
        val expected = PaginatedList(
            data = listOf(AnimeCharacter(character = Character(id = 66171), role = "Main")),
            paging = PagingData(limit = 1),
        )
        coEvery { anime.getAnimeCharacters(animeId = 42897, limit = 1, offset = 0, fields = fields) } returns expected

        assertSame(
            expected,
            anime.getAnimeCharactersWithResult(animeId = 42897, limit = 1, offset = 0, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.getAnimeCharacters(animeId = 42897, limit = 1, offset = 0, fields = fields)
        }
    }

    @Test
    fun `getAnimeDetailsWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(AnimeField.TITLE)
        val expected = Anime(id = 42, title = "Answer")
        coEvery { anime.getAnimeDetails(animeId = 42, fields = fields) } returns expected

        assertSame(expected, anime.getAnimeDetailsWithResult(animeId = 42, fields = fields).getOrThrow())

        coVerify(exactly = 1) { anime.getAnimeDetails(animeId = 42, fields = fields) }
    }

    @Test
    fun `getAnimeDetailsWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getAnimeDetails(animeId = 42) } throws exception

        val result = anime.getAnimeDetailsWithResult(animeId = 42)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getAnimeDetailsWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getAnimeDetails(animeId = 42) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            anime.getAnimeDetailsWithResult(animeId = 42)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `getAnimeRankingWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(AnimeField.RANK)
        val expected = PaginatedList(
            data = listOf(RankedAnime(Anime(id = 1, title = "One"), rank = 1)),
            paging = PagingData(limit = 2),
        )
        coEvery {
            anime.getAnimeRanking(
                rankingType = AnimeRankingType.Airing,
                limit = 2,
                offset = 4,
                fields = fields,
            )
        } returns expected

        assertSame(
            expected,
            anime.getAnimeRankingWithResult(
                rankingType = AnimeRankingType.Airing,
                limit = 2,
                offset = 4,
                fields = fields,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.getAnimeRanking(
                rankingType = AnimeRankingType.Airing,
                limit = 2,
                offset = 4,
                fields = fields,
            )
        }
    }

    @Test
    fun `getAnimeRankingWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getAnimeRanking(rankingType = AnimeRankingType.Airing) } throws exception

        val result = anime.getAnimeRankingWithResult(rankingType = AnimeRankingType.Airing)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getAnimeRankingWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getAnimeRanking(rankingType = AnimeRankingType.Airing) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            anime.getAnimeRankingWithResult(rankingType = AnimeRankingType.Airing)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `getSeasonalAnimeWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(AnimeField.START_SEASON)
        val expected = PaginatedList(
            data = listOf(Anime(id = 1, title = "One")),
            paging = PagingData(),
        )
        coEvery {
            anime.getSeasonalAnime(
                year = 2025,
                season = Season.Winter,
                sort = SeasonalAnimeSort.AnimeScore,
                limit = 5,
                offset = 1,
                fields = fields,
            )
        } returns expected

        assertSame(
            expected,
            anime.getSeasonalAnimeWithResult(
                year = 2025,
                season = Season.Winter,
                sort = SeasonalAnimeSort.AnimeScore,
                limit = 5,
                offset = 1,
                fields = fields,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.getSeasonalAnime(
                year = 2025,
                season = Season.Winter,
                sort = SeasonalAnimeSort.AnimeScore,
                limit = 5,
                offset = 1,
                fields = fields,
            )
        }
    }

    @Test
    fun `getSeasonalAnimeWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getSeasonalAnime(year = 2025, season = Season.Winter) } throws exception

        val result = anime.getSeasonalAnimeWithResult(year = 2025, season = Season.Winter)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getSeasonalAnimeWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getSeasonalAnime(year = 2025, season = Season.Winter) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            anime.getSeasonalAnimeWithResult(year = 2025, season = Season.Winter)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `getSuggestedAnimeWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val fields = listOf(AnimeField.TITLE)
        val expected = PaginatedList(
            data = listOf(Anime(id = 1, title = "One")),
            paging = PagingData(limit = 1),
        )
        coEvery { anime.getSuggestedAnime(limit = 1, offset = 2, fields = fields) } returns expected

        assertSame(
            expected,
            anime.getSuggestedAnimeWithResult(limit = 1, offset = 2, fields = fields).getOrThrow(),
        )

        coVerify(exactly = 1) { anime.getSuggestedAnime(limit = 1, offset = 2, fields = fields) }
    }

    @Test
    fun `getSuggestedAnimeWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getSuggestedAnime() } throws exception

        val result = anime.getSuggestedAnimeWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getSuggestedAnimeWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getSuggestedAnime() } throws exception

        val thrown = assertFailsWith<CancellationException> { anime.getSuggestedAnimeWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `getUserAnimeListWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val expected = PaginatedList(
            data = listOf(UserAnimeListItem(anime = Anime(id = 1, title = "One"))),
            paging = PagingData(limit = 2),
        )
        coEvery {
            anime.getUserAnimeList(
                userName = "someone",
                status = UserAnimeListStatusType.Completed,
                sortOption = UserAnimeListSortOption.Score,
                limit = 2,
                offset = 3,
            )
        } returns expected

        assertSame(
            expected,
            anime.getUserAnimeListWithResult(
                userName = "someone",
                status = UserAnimeListStatusType.Completed,
                sortOption = UserAnimeListSortOption.Score,
                limit = 2,
                offset = 3,
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.getUserAnimeList(
                userName = "someone",
                status = UserAnimeListStatusType.Completed,
                sortOption = UserAnimeListSortOption.Score,
                limit = 2,
                offset = 3,
            )
        }
    }

    @Test
    fun `getUserAnimeListWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.getUserAnimeList() } throws exception

        val result = anime.getUserAnimeListWithResult()

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `getUserAnimeListWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.getUserAnimeList() } throws exception

        val thrown = assertFailsWith<CancellationException> { anime.getUserAnimeListWithResult() }

        assertSame(exception, thrown)
    }

    @Test
    fun `updateUserAnimeListStatusWithResult delegates all parameters`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val expected = mockk<UserAnimeListStatus>()
        val tags = listOf("favorite")
        coEvery {
            anime.updateUserAnimeListStatus(
                animeId = 42,
                status = UserAnimeListStatusType.Completed,
                isRewatching = true,
                score = 9,
                numWatchedEpisodes = 12,
                priority = 1,
                numTimesRewatched = 2,
                rewatchValue = 5,
                tags = tags,
                comments = "great",
            )
        } returns expected

        assertSame(
            expected,
            anime.updateUserAnimeListStatusWithResult(
                animeId = 42,
                status = UserAnimeListStatusType.Completed,
                isRewatching = true,
                score = 9,
                numWatchedEpisodes = 12,
                priority = 1,
                numTimesRewatched = 2,
                rewatchValue = 5,
                tags = tags,
                comments = "great",
            ).getOrThrow(),
        )

        coVerify(exactly = 1) {
            anime.updateUserAnimeListStatus(
                animeId = 42,
                status = UserAnimeListStatusType.Completed,
                isRewatching = true,
                score = 9,
                numWatchedEpisodes = 12,
                priority = 1,
                numTimesRewatched = 2,
                rewatchValue = 5,
                tags = tags,
                comments = "great",
            )
        }
    }

    @Test
    fun `updateUserAnimeListStatusWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.updateUserAnimeListStatus(animeId = 42) } throws exception

        val result = anime.updateUserAnimeListStatusWithResult(animeId = 42)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `updateUserAnimeListStatusWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.updateUserAnimeListStatus(animeId = 42) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            anime.updateUserAnimeListStatusWithResult(animeId = 42)
        }

        assertSame(exception, thrown)
    }

    @Test
    fun `deleteUserAnimeListItemWithResult delegates anime ID`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        coEvery { anime.deleteUserAnimeListItem(animeId = 42) } returns Unit

        assertSame(Unit, anime.deleteUserAnimeListItemWithResult(animeId = 42).getOrThrow())

        coVerify(exactly = 1) { anime.deleteUserAnimeListItem(animeId = 42) }
    }

    @Test
    fun `deleteUserAnimeListItemWithResult returns delegate exception as failure`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = IllegalStateException("Delegate failed")
        coEvery { anime.deleteUserAnimeListItem(animeId = 42) } throws exception

        val result = anime.deleteUserAnimeListItemWithResult(animeId = 42)

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `deleteUserAnimeListItemWithResult propagates cancellation`() = runTest {
        val anime = mockk<KoaniClient.Anime>()
        val exception = CancellationException("Cancelled")
        coEvery { anime.deleteUserAnimeListItem(animeId = 42) } throws exception

        val thrown = assertFailsWith<CancellationException> {
            anime.deleteUserAnimeListItemWithResult(animeId = 42)
        }

        assertSame(exception, thrown)
    }
}
